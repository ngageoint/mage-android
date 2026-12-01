package mil.nga.giat.mage.form.edit.dialog

import android.os.Bundle
import android.view.*
import android.widget.BaseAdapter
import android.widget.CheckedTextView
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.DialogFragment
import mil.nga.giat.mage.R
import mil.nga.giat.mage.databinding.DialogSelectFieldBinding
import org.apache.commons.lang3.StringUtils
import kotlin.collections.ArrayList

class SelectFieldDialog : DialogFragment() {

  interface SelectFieldDialogListener {
    fun onSelect(choices: List<String>)
  }

  private sealed class Row {
    data class Header(val label: String) : Row()
    data class Item(val value: String) : Row()
  }

  private lateinit var binding: DialogSelectFieldBinding
  private lateinit var adapter: ChoiceAdapter

  private var title: String? = null
  private var multi: Boolean = false

  private var choices: List<String> = ArrayList()
  private var recentChoices: List<String> = ArrayList()
  private var selectedChoices: MutableList<String> = ArrayList()
  private var filteredChoices = ArrayList<String>()
  private var query: String = ""

  var listener: SelectFieldDialogListener? = null

  companion object {
    private const val TITLE_KEY = "TITLE_KEY"
    private const val MULTI_SELECT_KEY = "MULTI_SELECT_KEY"
    private const val VALUE_KEY = "VALUE_KEY"
    private const val CHOICES_KEY = "CHOICES_KEY"
    private const val RECENT_CHOICES_KEY = "RECENT_CHOICES_KEY"

    fun newInstance(
      title: String,
      choices: List<String>,
      value: String?,
      recentChoices: List<String> = emptyList()
    ): SelectFieldDialog {
      val fragment = SelectFieldDialog()
      val bundle = Bundle()
      bundle.putString(TITLE_KEY, title)
      bundle.putBoolean(MULTI_SELECT_KEY, false)
      bundle.putString(VALUE_KEY, value)
      bundle.putStringArray(CHOICES_KEY, choices.toTypedArray())
      bundle.putStringArray(RECENT_CHOICES_KEY, recentChoices.toTypedArray())

      fragment.setStyle(STYLE_NO_TITLE, 0)
      fragment.isCancelable = false
      fragment.arguments = bundle

      return fragment
    }

    fun newInstance(
      title: String,
      choices: List<String>,
      value: List<String>?,
      recentChoices: List<String> = emptyList()
    ): SelectFieldDialog {
      val fragment = SelectFieldDialog()
      val bundle = Bundle()
      bundle.putString(TITLE_KEY, title)
      bundle.putBoolean(MULTI_SELECT_KEY, true)
      bundle.putStringArray(VALUE_KEY, value?.toTypedArray())
      bundle.putStringArray(CHOICES_KEY, choices.toTypedArray())
      bundle.putStringArray(RECENT_CHOICES_KEY, recentChoices.toTypedArray())

      fragment.setStyle(STYLE_NO_TITLE, 0)
      fragment.isCancelable = false
      fragment.arguments = bundle

      return fragment
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    setStyle(STYLE_NORMAL, R.style.AppTheme_Dialog_Fullscreen)

    title = arguments?.getString(TITLE_KEY, null)
    val choices = arguments?.getStringArray(CHOICES_KEY)
    if (choices != null) {
      this.choices = choices.asList()
    }

    recentChoices = arguments?.getStringArray(RECENT_CHOICES_KEY)?.asList() ?: emptyList()

    multi = arguments?.getBoolean(MULTI_SELECT_KEY, false) ?: false
    if (multi) {
      selectedChoices = arguments?.getStringArray(VALUE_KEY)?.asList()?.toMutableList() ?: mutableListOf()
    } else {
      arguments?.getString(VALUE_KEY)?.let {
        selectedChoices.add(it)
      }
    }
  }

  override fun onCreateView(
    inflater: LayoutInflater,
    container: ViewGroup?,
    savedInstanceState: Bundle?
  ): View {
    binding = DialogSelectFieldBinding.inflate(inflater, container, false)
    return binding.root
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    binding.toolbar.setNavigationIcon(R.drawable.ic_close_white_24dp)
    binding.toolbar.setNavigationOnClickListener { dismiss() }
    binding.toolbar.title = title

    ViewCompat.setOnApplyWindowInsetsListener(binding.toolbar) { v: View, windowInsets: WindowInsetsCompat ->
      val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
      v.updatePadding(left = insets.left, right = insets.right)
      windowInsets
    }

    ViewCompat.setOnApplyWindowInsetsListener(binding.searchView) { v: View, windowInsets: WindowInsetsCompat ->
      val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
      v.updatePadding(left = insets.left, right = insets.right)
      windowInsets
    }

    ViewCompat.setOnApplyWindowInsetsListener(binding.selectedToolbar) { v: View, windowInsets: WindowInsetsCompat ->
      val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
      v.updatePadding(left = insets.left, right = insets.right)
      windowInsets
    }

    ViewCompat.setOnApplyWindowInsetsListener(binding.selectionContainer) { v, windowInsets ->
      val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
      v.updatePadding(left = insets.left, right = insets.right, bottom = insets.bottom)
      windowInsets
    }

    if (multi) {
      binding.toolbar.inflateMenu(R.menu.edit_select_menu)
    }

    filteredChoices.addAll(choices)

    adapter = ChoiceAdapter(buildRows())
    binding.listView.adapter = adapter
    binding.listView.choiceMode = ListView.CHOICE_MODE_NONE

    if (selectedChoices.isNotEmpty()) {
      binding.selectedChoices.text = getSelectedChoicesString(selectedChoices)
    }

    binding.listView.setOnItemClickListener { _, _, position, _ ->
      val row = adapter.getItem(position) as? Row.Item ?: return@setOnItemClickListener
      val selectedItem = row.value

      if (multi) {
        if (selectedChoices.contains(selectedItem)) {
          selectedChoices.remove(selectedItem)
        } else {
          selectedChoices.add(selectedItem)
        }
        adapter.notifyDataSetChanged()
        binding.selectedChoices.text = getSelectedChoicesString(selectedChoices)
      } else {
        selectedChoices.clear()
        selectedChoices.add(selectedItem)
        save()
      }
    }

    binding.searchView.isIconified = false
    binding.searchView.setIconifiedByDefault(false)
    binding.searchView.clearFocus()
    binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
      override fun onQueryTextSubmit(text: String): Boolean {
        return false
      }

      override fun onQueryTextChange(text: String): Boolean {
        onSearchTextChanged(text)
        return true
      }
    })

    binding.toolbar.setOnMenuItemClickListener { item ->
      when (item.itemId) {
        R.id.apply -> {
          save()
          true
        }
        else -> super.onOptionsItemSelected(item)
      }
    }

    binding.clear.setOnClickListener { clearSelected() }
  }

  private fun buildRows(): List<Row> {
    val rows = mutableListOf<Row>()

    if (query.isEmpty()) {
      val validRecentChoices = recentChoices.filter { filteredChoices.contains(it) }
      if (validRecentChoices.isNotEmpty()) {
        rows.add(Row.Header(getString(R.string.recent_choices)))
        validRecentChoices.forEach { rows.add(Row.Item(it)) }
        rows.add(Row.Header(getString(R.string.all_choices)))
      }
    }

    filteredChoices.forEach { rows.add(Row.Item(it)) }

    return rows
  }

  private fun getSelectedChoicesString(choices: List<String>): String {
    return choices.joinToString(", ")
  }

  private fun clearSelected() {
    selectedChoices.clear()
    adapter.notifyDataSetChanged()
    binding.selectedChoices.text = ""

    if (!multi) {
      save()
      dismiss()
    }
  }

  private fun save() {
    listener?.onSelect(selectedChoices)
    dismiss()
  }

  private fun onSearchTextChanged(text: String) {
    query = text

    filteredChoices.clear()

    for (position in choices.indices) {
      if (text.length <= choices[position].length) {
        val currentChoice = choices[position]
        if (StringUtils.containsIgnoreCase(currentChoice, text)) {
          filteredChoices.add(currentChoice)
        }
      }
    }

    adapter.updateRows(buildRows())
  }

  private inner class ChoiceAdapter(private var rows: List<Row>) : BaseAdapter() {

    fun updateRows(rows: List<Row>) {
      this.rows = rows
      notifyDataSetChanged()
    }

    override fun getCount() = rows.size

    override fun getItem(position: Int): Row = rows[position]

    override fun getItemId(position: Int) = position.toLong()

    override fun getViewTypeCount() = 2

    override fun getItemViewType(position: Int) = if (rows[position] is Row.Header) 0 else 1

    override fun isEnabled(position: Int) = rows[position] is Row.Item

    override fun areAllItemsEnabled() = rows.none { it is Row.Header }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
      return when (val row = rows[position]) {
        is Row.Header -> {
          val view = convertView ?: LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_choice_header, parent, false)
          view.findViewById<TextView>(R.id.header_label).text = row.label
          view
        }
        is Row.Item -> {
          val layout = if (multi) {
            android.R.layout.simple_list_item_multiple_choice
          } else {
            android.R.layout.simple_list_item_single_choice
          }
          val view = (convertView?.takeIf { it is CheckedTextView }
            ?: LayoutInflater.from(parent.context).inflate(layout, parent, false)) as CheckedTextView
          view.text = row.value
          view.isChecked = selectedChoices.contains(row.value)
          view
        }
      }
    }
  }
}
