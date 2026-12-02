package mil.nga.giat.mage.profile

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.junit4.MockKRule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import mil.nga.giat.mage.data.datasource.user.UserLocalDataSource
import mil.nga.giat.mage.data.repository.user.UserRepository
import mil.nga.giat.mage.database.model.user.User
import mil.nga.giat.mage.sdk.exceptions.UserException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import retrofit2.Response
import java.io.IOException

@ExperimentalCoroutinesApi
class ChangePasswordViewModelTest {

   @get:Rule
   val mockkRule = MockKRule(this)

   private val testScheduler = TestCoroutineScheduler()
   private val testDispatcher = StandardTestDispatcher(testScheduler)
   private val testScope = TestScope(testDispatcher + Job())

   @MockK private lateinit var mockUserRepository: UserRepository
   @MockK private lateinit var mockUserLocalDataSource: UserLocalDataSource
   @MockK private lateinit var mockUser: User

   private lateinit var viewModel: ChangePasswordViewModel

   @Before
   fun setUp() {
      Dispatchers.setMain(testDispatcher)

      every { mockUser.username } returns "jdoe"
      every { mockUser.displayName } returns "Jane Doe"
      every { mockUser.email } returns "jdoe@example.com"
      every { mockUserLocalDataSource.readCurrentUser() } returns mockUser

      viewModel = ChangePasswordViewModel(mockUserRepository, mockUserLocalDataSource)
   }

   @After
   fun tearDown() {
      Dispatchers.resetMain()
      testScope.coroutineContext[Job]?.cancel()
   }

   @Test
   fun `starts with an empty state`() {
      val state = viewModel.uiState.value

      assertEquals("", state.password)
      assertEquals("", state.newPassword)
      assertEquals("", state.newPasswordConfirm)
      assertNull(state.result)
      assertFalse(state.isSubmitting)
   }

   @Test
   fun `falls back to no username when there is no current user`() = testScope.runTest {
      every { mockUserLocalDataSource.readCurrentUser() } returns null
      val viewModelWithNoUser = ChangePasswordViewModel(mockUserRepository, mockUserLocalDataSource)

      coEvery {
         mockUserRepository.changePassword(null, "oldPassword", "newPassword1", "newPassword1")
      } returns Response.success(Unit)

      viewModelWithNoUser.onPasswordChanged("oldPassword")
      viewModelWithNoUser.onNewPasswordChanged("newPassword1")
      viewModelWithNoUser.onNewPasswordConfirmChanged("newPassword1")
      viewModelWithNoUser.changePassword()
      advanceUntilIdle()

      coVerify {
         mockUserRepository.changePassword(null, "oldPassword", "newPassword1", "newPassword1")
      }
   }

   @Test
   fun `swallows a UserException when reading the current user fails`() {
      every { mockUserLocalDataSource.readCurrentUser() } throws UserException("exception")

      ChangePasswordViewModel(mockUserRepository, mockUserLocalDataSource)
      // Constructing the view model should not throw
   }

   @Test
   fun `onPasswordChanged updates the password and clears its error`() {
      viewModel.onPasswordChanged("oldPassword")

      val state = viewModel.uiState.value
      assertEquals("oldPassword", state.password)
      assertNull(state.passwordError)
   }

   @Test
   fun `onNewPasswordChanged clears strength when the value is empty`() {
      viewModel.onNewPasswordChanged("aStrongPassword123!")
      assertNotNull(viewModel.uiState.value.passwordStrength)

      viewModel.onNewPasswordChanged("")

      val state = viewModel.uiState.value
      assertEquals("", state.newPassword)
      assertNull(state.passwordStrength)
   }

   @Test
   fun `onNewPasswordChanged sets a strength for a non-empty value`() {
      viewModel.onNewPasswordChanged("aStrongPassword123!")

      assertNotNull(viewModel.uiState.value.passwordStrength)
   }

   @Test
   fun `onNewPasswordConfirmChanged updates the value and clears its error`() {
      viewModel.onNewPasswordConfirmChanged("newPassword1")

      val state = viewModel.uiState.value
      assertEquals("newPassword1", state.newPasswordConfirm)
      assertNull(state.newPasswordConfirmError)
   }

   @Test
   fun `onResultHandled clears the result`() = testScope.runTest {
      coEvery {
         mockUserRepository.changePassword(any(), any(), any(), any())
      } returns Response.success(Unit)

      viewModel.onPasswordChanged("oldPassword")
      viewModel.onNewPasswordChanged("newPassword1")
      viewModel.onNewPasswordConfirmChanged("newPassword1")
      viewModel.changePassword()
      advanceUntilIdle()
      assertNotNull(viewModel.uiState.value.result)

      viewModel.onResultHandled()

      assertNull(viewModel.uiState.value.result)
   }

   @Test
   fun `changePassword requires a current password`() {
      viewModel.onNewPasswordChanged("newPassword1")
      viewModel.onNewPasswordConfirmChanged("newPassword1")

      viewModel.changePassword()

      assertEquals("Password is required", viewModel.uiState.value.passwordError)
      coVerify(exactly = 0) { mockUserRepository.changePassword(any(), any(), any(), any()) }
   }

   @Test
   fun `changePassword requires a new password`() {
      viewModel.onPasswordChanged("oldPassword")

      viewModel.changePassword()

      assertEquals("New Password is required", viewModel.uiState.value.newPasswordError)
      coVerify(exactly = 0) { mockUserRepository.changePassword(any(), any(), any(), any()) }
   }

   @Test
   fun `changePassword requires new password and confirmation to match`() {
      viewModel.onPasswordChanged("oldPassword")
      viewModel.onNewPasswordChanged("newPassword1")
      viewModel.onNewPasswordConfirmChanged("somethingElse")

      viewModel.changePassword()

      val state = viewModel.uiState.value
      assertEquals("Passwords do not match", state.newPasswordError)
      assertEquals("Passwords do not match", state.newPasswordConfirmError)
      coVerify(exactly = 0) { mockUserRepository.changePassword(any(), any(), any(), any()) }
   }

   @Test
   fun `changePassword rejects a new password that matches the current password`() {
      viewModel.onPasswordChanged("samePassword1")
      viewModel.onNewPasswordChanged("samePassword1")
      viewModel.onNewPasswordConfirmChanged("samePassword1")

      viewModel.changePassword()

      val state = viewModel.uiState.value
      assertEquals("New password cannot be the same as current password.", state.newPasswordError)
      assertEquals("New password cannot be the same as current password.", state.newPasswordConfirmError)
      coVerify(exactly = 0) { mockUserRepository.changePassword(any(), any(), any(), any()) }
   }

   @Test
   fun `changePassword succeeds and reports Success`() = testScope.runTest {
      coEvery {
         mockUserRepository.changePassword("jdoe", "oldPassword", "newPassword1", "newPassword1")
      } returns Response.success(Unit)

      viewModel.onPasswordChanged("oldPassword")
      viewModel.onNewPasswordChanged("newPassword1")
      viewModel.onNewPasswordConfirmChanged("newPassword1")
      viewModel.changePassword()

      assertTrue(viewModel.uiState.value.isSubmitting)

      advanceUntilIdle()

      val state = viewModel.uiState.value
      assertFalse(state.isSubmitting)
      assertEquals(ChangePasswordResult.Success, state.result)
      coVerify {
         mockUserRepository.changePassword("jdoe", "oldPassword", "newPassword1", "newPassword1")
      }
   }

   @Test
   fun `changePassword reports InvalidPassword and an inline error on 401`() = testScope.runTest {
      val errorResponse = Response.error<Unit>(401, "".toResponseBody("text/plain".toMediaType()))
      coEvery {
         mockUserRepository.changePassword("jdoe", "wrongPassword", "newPassword1", "newPassword1")
      } returns errorResponse

      viewModel.onPasswordChanged("wrongPassword")
      viewModel.onNewPasswordChanged("newPassword1")
      viewModel.onNewPasswordConfirmChanged("newPassword1")
      viewModel.changePassword()
      advanceUntilIdle()

      val state = viewModel.uiState.value
      assertEquals(ChangePasswordResult.InvalidPassword, state.result)
      assertEquals("Invalid password, please check your password and try again", state.passwordError)
      assertFalse(state.isSubmitting)
   }

   @Test
   fun `changePassword reports an Error result for other failure codes`() = testScope.runTest {
      val errorResponse = Response.error<Unit>(500, "server exploded".toResponseBody("text/plain".toMediaType()))
      coEvery {
         mockUserRepository.changePassword("jdoe", "oldPassword", "newPassword1", "newPassword1")
      } returns errorResponse

      viewModel.onPasswordChanged("oldPassword")
      viewModel.onNewPasswordChanged("newPassword1")
      viewModel.onNewPasswordConfirmChanged("newPassword1")
      viewModel.changePassword()
      advanceUntilIdle()

      val state = viewModel.uiState.value
      assertTrue(state.result is ChangePasswordResult.Error)
      assertFalse(state.isSubmitting)
   }

   @Test
   fun `changePassword reports NoConnection when the request throws`() = testScope.runTest {
      coEvery {
         mockUserRepository.changePassword("jdoe", "oldPassword", "newPassword1", "newPassword1")
      } throws IOException("no network")

      viewModel.onPasswordChanged("oldPassword")
      viewModel.onNewPasswordChanged("newPassword1")
      viewModel.onNewPasswordConfirmChanged("newPassword1")
      viewModel.changePassword()
      advanceUntilIdle()

      val state = viewModel.uiState.value
      assertEquals(ChangePasswordResult.NoConnection, state.result)
      assertFalse(state.isSubmitting)
   }
}
