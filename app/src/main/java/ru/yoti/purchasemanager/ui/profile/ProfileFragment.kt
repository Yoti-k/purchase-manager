package ru.yoti.purchasemanager.ui.profile

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.widget.SwitchCompat
import androidx.fragment.app.Fragment
import ru.yoti.purchasemanager.R

class ProfileFragment : Fragment() {

    private val preferences by lazy {
        requireContext().getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_profile, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val nameInput = view.findViewById<EditText>(R.id.profile_name_input)
        val businessInput = view.findViewById<EditText>(R.id.profile_business_input)
        val emailInput = view.findViewById<EditText>(R.id.profile_email_input)
        val notificationsSwitch = view.findViewById<SwitchCompat>(R.id.profile_notifications_switch)

        nameInput.setText(preferences.getString(KEY_USER_NAME, ""))
        businessInput.setText(preferences.getString(KEY_BUSINESS_NAME, ""))
        emailInput.setText(preferences.getString(KEY_EMAIL, ""))
        notificationsSwitch.isChecked = preferences.getBoolean(KEY_NOTIFICATIONS, true)

        view.findViewById<Button>(R.id.save_profile_button).setOnClickListener {
            preferences.edit()
                .putString(KEY_USER_NAME, nameInput.text.toString().trim())
                .putString(KEY_BUSINESS_NAME, businessInput.text.toString().trim())
                .putString(KEY_EMAIL, emailInput.text.toString().trim())
                .putBoolean(KEY_NOTIFICATIONS, notificationsSwitch.isChecked)
                .apply()

            Toast.makeText(requireContext(), getString(R.string.profile_saved), Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        private const val PREFERENCES_NAME = "purchase_manager_settings"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_BUSINESS_NAME = "business_name"
        private const val KEY_EMAIL = "email"
        private const val KEY_NOTIFICATIONS = "notifications_enabled"
    }
}
