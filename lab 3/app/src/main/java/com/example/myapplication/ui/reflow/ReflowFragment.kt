package com.example.myapplication.ui.reflow

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.Course
import com.example.myapplication.R
import com.example.myapplication.databinding.FragmentReflowBinding
import com.example.myapplication.ui.transform.TransformFragment.TransformAdapter
import com.example.myapplication.ui.transform.TransformViewModel

class ReflowFragment : Fragment() {

    private var _binding: FragmentReflowBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val transformViewModel = ViewModelProvider(requireActivity()).get(TransformViewModel::class.java)

        _binding = FragmentReflowBinding.inflate(inflater, container, false)
        val root: View = binding.root

        val recyclerView = binding.recyclerviewReflow

        val adapter = TransformAdapter(
            onCourseClick = { clickedCourse ->
                showCourseDetailsDialog(clickedCourse)
            },
            onEnrollClick = { /* Мы уже записаны, ничего не делаем */ }
        )
        recyclerView.adapter = adapter

        transformViewModel.courses.observe(viewLifecycleOwner) { courseList ->
            val enrolledCourses = courseList.filter { it.isEnrolled }
            adapter.submitList(enrolledCourses)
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
}