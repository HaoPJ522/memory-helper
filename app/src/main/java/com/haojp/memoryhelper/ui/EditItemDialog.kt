package com.haojp.memoryhelper.ui

import android.app.Dialog
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.haojp.memoryhelper.MainActivity
import com.haojp.memoryhelper.R
import com.haojp.memoryhelper.data.Store

/**
 * 添加 / 编辑知识点弹窗。
 */
class EditItemDialog : DialogFragment() {

    companion object {
        private const val ARG_ID = "item_id"
        fun newInstance(id: String?): EditItemDialog {
            val d = EditItemDialog()
            d.arguments = Bundle().apply { putString(ARG_ID, id) }
            return d
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val id = arguments?.getString(ARG_ID)
        val item = id?.let { Store.items(requireContext()).find { i -> i.id == it } }

        val view = requireActivity().layoutInflater.inflate(R.layout.dialog_edit, null)
        val etTitle = view.findViewById<EditText>(R.id.etTitle)
        val etContent = view.findViewById<EditText>(R.id.etContent)
        val etCat = view.findViewById<EditText>(R.id.etCat)
        val etHint = view.findViewById<EditText>(R.id.etHint)

        etTitle.setText(item?.title ?: "")
        etContent.setText(item?.content ?: "")
        etCat.setText(item?.cat ?: "")
        etHint.setText(item?.hint ?: "")

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(if (item == null) "添加知识点" else "编辑知识点")
            .setView(view)
            .setPositiveButton("保存", null) // 在下方覆写，避免校验失败时自动关闭
            .setNegativeButton("取消", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val title = etTitle.text.toString().trim()
                val content = etContent.text.toString().trim()
                if (title.isEmpty()) {
                    Toast.makeText(requireContext(), "请填写标题", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                if (content.isEmpty()) {
                    Toast.makeText(requireContext(), "请填写内容 / 答案", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val cat = etCat.text.toString().trim()
                val hint = etHint.text.toString().trim()

                if (item == null) {
                    Store.saveItem(requireContext(), Store.newItem(title, content, cat, hint))
                    Toast.makeText(requireContext(), "已添加 ✓", Toast.LENGTH_SHORT).show()
                } else {
                    Store.saveItem(
                        requireContext(),
                        item.copy(
                            title = title,
                            content = content,
                            cat = cat,
                            hint = hint,
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                    Toast.makeText(requireContext(), "已保存修改", Toast.LENGTH_SHORT).show()
                }
                (activity as? MainActivity)?.refreshCurrent()
                dialog.dismiss()
            }
        }
        return dialog
    }
}
