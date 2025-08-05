package com.example.moneytracking

import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.Patterns
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.EditText
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.navigation.fragment.findNavController

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [ProfileFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class ProfileFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null
    private lateinit var oldPasswordInput: EditText
    private lateinit var newPasswordInput: EditText
    private lateinit var reEnterNewPasswordInput: EditText
    private lateinit var firstNameInput: EditText
    private lateinit var lastNameInput: EditText
    private lateinit var emailInput: EditText
    private lateinit var newPasswordMismatchText: TextView
    private lateinit var oldPasswordWarningText: TextView
    private lateinit var oldPasswordInputLayout: RelativeLayout
    private lateinit var newPasswordInputLayout: RelativeLayout
    private lateinit var reEnterNewPasswordInputLayout: RelativeLayout
    private lateinit var emailWarningText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        oldPasswordInput = view.findViewById(R.id.oldPasswordInput)
        newPasswordInput = view.findViewById(R.id.newPasswordInput)
        reEnterNewPasswordInput = view.findViewById(R.id.reEnterNewPasswordInput)
        firstNameInput = view.findViewById(R.id.firstNameInput)
        lastNameInput = view.findViewById(R.id.lastNameInput)
        emailInput = view.findViewById(R.id.emailInput)
        newPasswordMismatchText = view.findViewById(R.id.newPasswordMismatchText)
        oldPasswordWarningText = view.findViewById(R.id.oldPasswordWarningText)
        oldPasswordInputLayout = view.findViewById(R.id.oldPasswordInputLayout)
        newPasswordInputLayout = view.findViewById(R.id.newPasswordInputLayout)
        reEnterNewPasswordInputLayout = view.findViewById(R.id.reEnterNewPasswordInputLayout)
        emailWarningText = view.findViewById(R.id.emailWarningText)

        val toggleOldPasswordVisibility = view.findViewById<ImageView>(R.id.toggleOldPasswordVisibility)
        val toggleNewPasswordVisibility = view.findViewById<ImageView>(R.id.toggleNewPasswordVisibility)
        val toggleReEnterNewPasswordVisibility = view.findViewById<ImageView>(R.id.toggleReEnterNewPasswordVisibility)


        val shakeAnimation = AnimationUtils.loadAnimation(requireContext(), R.anim.shake)

        // Reset the background of the EditText when the user starts typing
        val resetBackgroundTextWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Reset the background of the EditText that triggered the event
                (view?.findFocus() as? EditText)?.setBackgroundResource(R.drawable.long_input_rectangle)
                oldPasswordWarningText.visibility = View.GONE
            }

            override fun afterTextChanged(s: Editable?) {}
        }

        // Add the TextWatcher to all the EditTexts
        oldPasswordInput.addTextChangedListener(resetBackgroundTextWatcher)
        newPasswordInput.addTextChangedListener(resetBackgroundTextWatcher)
        reEnterNewPasswordInput.addTextChangedListener(resetBackgroundTextWatcher)
        firstNameInput.addTextChangedListener(resetBackgroundTextWatcher)
        lastNameInput.addTextChangedListener(resetBackgroundTextWatcher)
        emailInput.addTextChangedListener(resetBackgroundTextWatcher)


        // Validate new password and re-enter new password
        val newPasswordTextWater = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                validateNewPasswords()
            }

            override fun afterTextChanged(s: Editable?) {}
        }

        // Add the TextWatcher to the new password and re-enter new password EditTexts
        newPasswordInput.addTextChangedListener(newPasswordTextWater)
        reEnterNewPasswordInput.addTextChangedListener(newPasswordTextWater)


        // Validate the email address
        val emailTextWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                validateEmail()
            }

            override fun afterTextChanged(s: Editable?) {}
        }

        //Add the TextWatcher to email input
        emailInput.addTextChangedListener(emailTextWatcher)


// Save button click listener
        view.findViewById<View>(R.id.save_button).setOnClickListener {
            val isEmptyFirstNameInput = firstNameInput.text.toString().isEmpty()
            val isEmptyLastNameInput = lastNameInput.text.toString().isEmpty()
            val isEmptyEmailInput = emailInput.text.toString().isEmpty()
            val isEmptyOldPasswordInput = oldPasswordInput.text.toString().isEmpty()
            val isEmptyNewPasswordInput = newPasswordInput.text.toString().isEmpty()
            val isEmptyReEnterNewPasswordInput = reEnterNewPasswordInput.text.toString().isEmpty()

            if (isEmptyNewPasswordInput) {
                // All fields can be empty
                if (isEmptyFirstNameInput || isEmptyLastNameInput || isEmptyEmailInput) {
                    // Show warning for empty fields
                    if (isEmptyFirstNameInput) {
                        firstNameInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
                        firstNameInput.startAnimation(shakeAnimation)
                    }
                    if (isEmptyLastNameInput) {
                        lastNameInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
                        lastNameInput.startAnimation(shakeAnimation)
                    }
                    if (isEmptyEmailInput) {
                        emailInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
                        emailInput.startAnimation(shakeAnimation)
                    }
                } else {
                    findNavController().navigateUp() // Navigate back to the previous fragment
                }
            } else {
                // All password fields must be filled and new passwords must match
                if (isEmptyOldPasswordInput || isEmptyReEnterNewPasswordInput){
                    // Show warning for password fields
                    if (isEmptyOldPasswordInput) {
                        oldPasswordInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
                        oldPasswordInputLayout.startAnimation(shakeAnimation)
                    }
                    if (isEmptyReEnterNewPasswordInput) {
                        reEnterNewPasswordInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
                        reEnterNewPasswordInputLayout.startAnimation(shakeAnimation)
                    }
                } else {
                    validateOldPassword()
                }
            }
        }



        // Show or hide the old password when the user clicks the eye icon
        toggleOldPasswordVisibility.setOnClickListener {
            if (oldPasswordInput.inputType == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD) {
                oldPasswordInput.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                toggleOldPasswordVisibility.setImageResource(R.drawable.ic_visibility_off)
            } else {
                oldPasswordInput.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                toggleOldPasswordVisibility.setImageResource(R.drawable.ic_visibility)
            }
            // Set the font family explicitly
            oldPasswordInput.typeface = ResourcesCompat.getFont(requireContext(), R.font.abhaya_libre_family)
            // Move the cursor to the end of the text
            oldPasswordInput.setSelection(oldPasswordInput.text.length)
        }

        // Show or hide the new password when the user clicks the eye icon
        toggleNewPasswordVisibility.setOnClickListener {
            if (newPasswordInput.inputType == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD) {
                newPasswordInput.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                toggleNewPasswordVisibility.setImageResource(R.drawable.ic_visibility_off)
            } else {
                newPasswordInput.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                toggleNewPasswordVisibility.setImageResource(R.drawable.ic_visibility)
            }
            // Set the font family explicitly
            newPasswordInput.typeface = ResourcesCompat.getFont(requireContext(), R.font.abhaya_libre_family)
            // Move the cursor to the end of the text
            newPasswordInput.setSelection(newPasswordInput.text.length)
        }

        // Show or hide the re-enter new password when the user clicks the eye icon
        toggleReEnterNewPasswordVisibility.setOnClickListener {
            if (reEnterNewPasswordInput.inputType == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD) {
                reEnterNewPasswordInput.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                toggleReEnterNewPasswordVisibility.setImageResource(R.drawable.ic_visibility_off)
            } else {
                reEnterNewPasswordInput.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                toggleReEnterNewPasswordVisibility.setImageResource(R.drawable.ic_visibility)
            }
            // Set the font family explicitly
            reEnterNewPasswordInput.typeface = ResourcesCompat.getFont(requireContext(), R.font.abhaya_libre_family)
            // Move the cursor to the end of the text
            reEnterNewPasswordInput.setSelection(reEnterNewPasswordInput.text.length)
        }

        //Cancel button
        view.findViewById<View>(R.id.cancel_button).setOnClickListener {
            findNavController().navigateUp() // Navigate back to the previous fragment
        }


        return view
        // Inflate the layout for this fragment
//        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    // Validate the new passwords
    private fun validateNewPasswords() {
        val password = newPasswordInput.text.toString()
        val reEnterPassword = reEnterNewPasswordInput.text.toString()

        if (password.isNotEmpty() && reEnterPassword.isNotEmpty() && password != reEnterPassword) {
            reEnterNewPasswordInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
            newPasswordMismatchText.visibility = View.VISIBLE
        } else {
            reEnterNewPasswordInput.setBackgroundResource(R.drawable.long_input_rectangle)
            newPasswordMismatchText.visibility = View.GONE
        }
    }

    // Validate the old password
    private fun validateOldPassword() {
        val oldPassword = oldPasswordInput.text.toString()
        if (oldPassword.length < 8) {
            oldPasswordInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
            oldPasswordWarningText.visibility = View.VISIBLE
        } else {
            oldPasswordInput.setBackgroundResource(R.drawable.long_input_rectangle)
            oldPasswordWarningText.visibility = View.GONE
            findNavController().navigateUp() // Navigate back to the previous fragment
        }
    }


    // Validate the email
    private fun validateEmail() {
        val email = emailInput.text.toString()
        if (email.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
            emailWarningText.visibility = View.VISIBLE
        } else {
            emailInput.setBackgroundResource(R.drawable.long_input_rectangle)
            emailWarningText.visibility = View.GONE
        }
    }


    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment ProfileFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            ProfileFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}