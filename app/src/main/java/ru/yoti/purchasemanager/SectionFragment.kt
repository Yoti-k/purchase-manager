package ru.yoti.purchasemanager

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

/** Reusable placeholder fragment for the app's navigation sections. */
class SectionFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val context = requireContext()
        val title = arguments?.getString(ARG_TITLE).orEmpty()
        val description = arguments?.getString(ARG_DESCRIPTION).orEmpty()

        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(
                resources.getDimensionPixelSize(R.dimen.screen_padding),
                resources.getDimensionPixelSize(R.dimen.screen_padding),
                resources.getDimensionPixelSize(R.dimen.screen_padding),
                resources.getDimensionPixelSize(R.dimen.screen_padding)
            )
            setBackgroundColor(ContextCompat.getColor(context, R.color.screen_background))
        }

        val heading = TextView(context).apply {
            text = title
            textSize = 26f
            gravity = Gravity.CENTER
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        val details = TextView(context).apply {
            text = description
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            setPadding(0, resources.getDimensionPixelSize(R.dimen.content_spacing), 0, 0)
        }
        val status = TextView(context).apply {
            text = getString(R.string.placeholder_status)
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(ContextCompat.getColor(context, R.color.color_primary))
            setPadding(0, resources.getDimensionPixelSize(R.dimen.content_spacing), 0, 0)
        }

        listOf(heading, details, status).forEach { textView ->
            content.addView(textView, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ))
        }
        return content
    }

    companion object {
        private const val ARG_TITLE = "section_title"
        private const val ARG_DESCRIPTION = "section_description"

        fun newInstance(title: String, description: String) = SectionFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_TITLE, title)
                putString(ARG_DESCRIPTION, description)
            }
        }
    }
}
