package com.example.myapplication.ui.transform

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.Course
import com.example.myapplication.R
import com.example.myapplication.databinding.FragmentTransformBinding
import com.example.myapplication.databinding.ItemTransformBinding

class TransformFragment : Fragment() {

    private var _binding: FragmentTransformBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Использование requireActivity() гарантирует, что мы делимся этой же ViewModel с Reflow фрагментом
        val transformViewModel = ViewModelProvider(requireActivity()).get(TransformViewModel::class.java)
        _binding = FragmentTransformBinding.inflate(inflater, container, false)
        val root: View = binding.root

        val recyclerView = binding.recyclerviewTransform

        val adapter = TransformAdapter(
            onCourseClick = { clickedCourse ->
                showCourseDetailsDialog(clickedCourse)
            },
            onEnrollClick = { enrolledCourse ->
                transformViewModel.enrollInCourse(enrolledCourse.id)
                Toast.makeText(
                    requireContext(),
                    "Ви успішно записалися на курс: ${enrolledCourse.name}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
        recyclerView.adapter = adapter

        transformViewModel.courses.observe(viewLifecycleOwner) { courseList ->
            adapter.submitList(courseList)
        }
        return root
    }

    private fun showCourseDetailsDialog(course: Course) {
        val commentsText = if (course.commentsList.isNotEmpty()) {
            course.commentsList.joinToString(separator = "\n\n") { "💬 \"$it\"" }
        } else {
            "Відгуків поки немає."
        }

        val dialogMessage = """
            Викладач: ${course.teacher}
            Вартість: ${course.price}
            
            ⭐ Середня оцінка: ${course.rating}
            👥 Учасників: ${course.membersCount}
            
            Останні коментарі (${course.commentsCount}):
            $commentsText
        """.trimIndent()

        AlertDialog.Builder(requireContext())
            .setTitle(course.name)
            .setMessage(dialogMessage)
            .setPositiveButton("Зрозуміло") { dialog, _ -> dialog.dismiss() }
            .create()
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    class TransformAdapter(
        private val onCourseClick: (Course) -> Unit,
        private val onEnrollClick: (Course) -> Unit
    ) : ListAdapter<Course, TransformViewHolder>(object : DiffUtil.ItemCallback<Course>() {

        override fun areItemsTheSame(oldItem: Course, newItem: Course): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Course, newItem: Course): Boolean =
            oldItem == newItem
    }) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransformViewHolder {
            val binding = ItemTransformBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return TransformViewHolder(binding)
        }

        override fun onBindViewHolder(holder: TransformViewHolder, position: Int) {
            val course = getItem(position)

            holder.courseName.text = course.name
            holder.teacher?.text = "${course.teacher}"
            holder.price?.text = "Ціна: ${course.price}"

            holder.imageView.setImageDrawable(
                ResourcesCompat.getDrawable(holder.imageView.resources, course.avatarRes, null)
            )

            holder.itemView.setOnClickListener {
                onCourseClick(course)
            }

            holder.buttonEnroll?.setOnClickListener {
                onEnrollClick(course)
            }
        }
    }

    class TransformViewHolder(binding: ItemTransformBinding) :
        RecyclerView.ViewHolder(binding.root) {

        val imageView: ImageView = binding.imageViewItemTransform
        val courseName: TextView = binding.textViewCourseName
        val teacher: TextView? = binding.root.findViewById(R.id.textViewTeacher)
        val price: TextView? = binding.root.findViewById(R.id.textViewPrice)
        val buttonEnroll: Button? = binding.root.findViewById(R.id.button)
    }
}