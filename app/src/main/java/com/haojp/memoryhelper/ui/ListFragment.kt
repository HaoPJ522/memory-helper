package com.haojp.memoryhelper.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.haojp.memoryhelper.R
import com.haojp.memoryhelper.data.Store
import com.haojp.memoryhelper.model.StudyItem

/**
 * 知识点：搜索 + 分类筛选 + 全量卡片列表。
 */
class ListFragment : Fragment(), Refreshable {

    private lateinit var adapter: ItemAdapter
    private lateinit var rv: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var etSearch: EditText
    private lateinit var spCat: Spinner

    private var keyword = ""
    private var catFilter = ""
    private var allItems: List<StudyItem> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_list, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        rv = view.findViewById(R.id.rvAll)
        tvEmpty = view.findViewById(R.id.tvEmpty)
        etSearch = view.findViewById(R.id.etSearch)
        spCat = view.findViewById(R.id.spCat)

        adapter = ItemAdapter(
            onEdit = { item -> EditItemDialog.newInstance(item.id).show(parentFragmentManager, "edit") },
            onDelete = { item ->
                Store.deleteItem(requireContext(), item.id)
                Toast.makeText(requireContext(), "已删除「${item.title}」", Toast.LENGTH_SHORT).show()
                refresh()
            }
        )
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                keyword = s?.toString()?.trim() ?: ""
                applyFilter()
            }
        })

        spCat.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                catFilter = parent?.getItemAtPosition(pos)?.toString() ?: ""
                if (catFilter == "全部分类") catFilter = ""
                applyFilter()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    override fun refresh() {
        if (!isAdded) return
        allItems = Store.items(requireContext()).sortedBy { it.nextReviewAt }

        // 更新分类下拉
        val cats = listOf("全部分类") + allItems.map { it.cat }.filter { it.isNotEmpty() }.distinct()
        val spAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, cats)
        spCat.adapter = spAdapter
        val keep = if (catFilter.isEmpty()) 0 else cats.indexOf(catFilter).coerceAtLeast(0)
        spCat.setSelection(keep)

        applyFilter()
    }

    private fun applyFilter() {
        var list = allItems
        if (catFilter.isNotEmpty()) list = list.filter { it.cat == catFilter }
        if (keyword.isNotEmpty()) {
            val kw = keyword.lowercase()
            list = list.filter {
                (it.title + "\n" + it.content + "\n" + it.cat + "\n" + it.hint).lowercase().contains(kw)
            }
        }
        adapter.submit(list)
        tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        tvEmpty.text = if (allItems.isEmpty()) "知识点列表为空 📚" else "没有匹配的知识点 🔍"
    }
}
