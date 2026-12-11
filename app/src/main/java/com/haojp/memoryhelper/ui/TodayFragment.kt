package com.haojp.memoryhelper.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.haojp.memoryhelper.MainActivity
import com.haojp.memoryhelper.R
import com.haojp.memoryhelper.ReviewActivity
import com.haojp.memoryhelper.data.Store

/**
 * 今日：待复习横幅 + 到期列表 + 一键开始复习。
 */
class TodayFragment : Fragment(), Refreshable {

    private lateinit var adapter: ItemAdapter
    private lateinit var rv: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var bannerTitle: TextView
    private lateinit var bannerSub: TextView
    private lateinit var btnStart: MaterialButton

    private val reviewLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.getStringExtra("message")?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        }
        refresh()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_today, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        rv = view.findViewById(R.id.rvDue)
        tvEmpty = view.findViewById(R.id.tvEmpty)
        bannerTitle = view.findViewById(R.id.bannerTitle)
        bannerSub = view.findViewById(R.id.bannerSub)
        btnStart = view.findViewById(R.id.btnStartReview)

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

        btnStart.setOnClickListener { reviewLauncher.launch(Intent(requireContext(), ReviewActivity::class.java)) }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    override fun refresh() {
        if (!isAdded) return
        val ctx = requireContext()
        val all = Store.items(ctx)
        val due = Store.dueItems(ctx)

        if (all.isEmpty()) {
            bannerTitle.text = "还没有知识点 🌱"
            bannerSub.text = "点击右下角 ＋ 添加第一个要背诵的内容"
            btnStart.visibility = View.GONE
            tvEmpty.visibility = View.VISIBLE
            tvEmpty.text = "知识点列表为空"
            adapter.submit(emptyList())
            return
        }

        if (due.isNotEmpty()) {
            bannerTitle.text = "今天有 ${due.size} 个知识点待复习 🎯"
            bannerSub.text = "按遗忘曲线及时复习，记忆留存率可提升至 90% 以上"
            btnStart.visibility = View.VISIBLE
            btnStart.text = "开始复习 →"
            tvEmpty.visibility = View.GONE
        } else {
            bannerTitle.text = "今日复习任务已完成 🎉"
            bannerSub.text = "暂无待复习内容，继续保持！"
            btnStart.visibility = View.GONE
            tvEmpty.visibility = View.VISIBLE
            tvEmpty.text = "暂无待复习内容 👍"
        }
        adapter.submit(due)
    }
}
