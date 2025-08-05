package com.example.moneytracking

import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.navigation.fragment.findNavController
import android.util.Patterns

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [SignUpFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class SignUpFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    private lateinit var passwordInput: EditText
    private lateinit var reEnterPasswordInput: EditText
    private lateinit var passwordMismatchText: TextView
    private lateinit var emailInput: EditText
    private lateinit var lastNameInput: EditText
    private lateinit var firstNameInput: EditText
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
        val view = inflater.inflate(R.layout.fragment_sign_up, container, false)

        passwordInput = view.findViewById(R.id.passwordInput)
        reEnterPasswordInput = view.findViewById(R.id.reEnterPasswordInput)
        passwordMismatchText = view.findViewById(R.id.passwordMismatchText)
        emailInput = view.findViewById(R.id.emailInput)
        lastNameInput = view.findViewById(R.id.lastNameInput)
        firstNameInput = view.findViewById(R.id.firstNameInput)
        emailWarningText = view.findViewById(R.id.emailWarningText)

        val togglePasswordVisibility = view.findViewById<ImageView>(R.id.togglePasswordVisibility)
        val toggleReEnterPasswordVisibility = view.findViewById<ImageView>(R.id.toggleReEnterPasswordVisibility)
        val signUpButton = view.findViewById<LinearLayout>(R.id.sign_up_button)
        val loginButton = view.findViewById<LinearLayout>(R.id.login_button)
        val passwordInputLayout = view.findViewById<RelativeLayout>(R.id.passwordInputLayout)
        val re_enter_passwordInputLayout = view.findViewById<RelativeLayout>(R.id.re_enter_passwordInputLayout)


        // Validate the passwords
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                validatePasswords()
            }

            override fun afterTextChanged(s: Editable?) {}
        }

        // Add a text watcher to the password and re-enter password inputs
        passwordInput.addTextChangedListener(textWatcher)
        reEnterPasswordInput.addTextChangedListener(textWatcher)


        // Reset the background of the EditText when the user starts typing
        val resetBackgroundTextWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Reset the background of the EditText that triggered the event
                (view?.findFocus() as? EditText)?.setBackgroundResource(R.drawable.long_input_rectangle)
            }

            override fun afterTextChanged(s: Editable?) {}
        }

        // Apply the text watcher to all input fields
        passwordInput.addTextChangedListener(resetBackgroundTextWatcher)
//        reEnterPasswordInput.addTextChangedListener(resetBackgroundTextWatcher)
        emailInput.addTextChangedListener(resetBackgroundTextWatcher)
        lastNameInput.addTextChangedListener(resetBackgroundTextWatcher)
        firstNameInput.addTextChangedListener(resetBackgroundTextWatcher)


        // Validate the email
        emailInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                validateEmail()
            }

            override fun afterTextChanged(s: Editable?) {}
        })


        // Show or hide the password when the user clicks the eye icon
        togglePasswordVisibility.setOnClickListener {
            if (passwordInput.inputType == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD) {
                passwordInput.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                togglePasswordVisibility.setImageResource(R.drawable.ic_visibility_off)
            } else {
                passwordInput.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                togglePasswordVisibility.setImageResource(R.drawable.ic_visibility)
            }
            // Set the font family explicitly
            passwordInput.typeface = ResourcesCompat.getFont(requireContext(), R.font.abhaya_libre_family)
            // Move the cursor to the end of the text
            passwordInput.setSelection(passwordInput.text.length)
        }


        // Show or hide the re-entered password when the user clicks the eye icon
        toggleReEnterPasswordVisibility.setOnClickListener {
            if (reEnterPasswordInput.inputType == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD) {
                reEnterPasswordInput.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                toggleReEnterPasswordVisibility.setImageResource(R.drawable.ic_visibility_off)
            } else {
                reEnterPasswordInput.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                toggleReEnterPasswordVisibility.setImageResource(R.drawable.ic_visibility)
            }
            // Set the font family explicitly
            reEnterPasswordInput.typeface = ResourcesCompat.getFont(requireContext(), R.font.abhaya_libre_family)
            // Move the cursor to the end of the text
            reEnterPasswordInput.setSelection(reEnterPasswordInput.text.length)
        }


        // Sign Up Button
        signUpButton.setOnClickListener {
            val isPasswordEmpty = passwordInput.text.toString().isEmpty()
            val isReEnterPasswordEmpty = reEnterPasswordInput.text.toString().isEmpty()
            val isEmailEmpty = emailInput.text.toString().isEmpty()
            val isLastNameEmpty = lastNameInput.text.toString().isEmpty()
            val isFirstNameEmpty = firstNameInput.text.toString().isEmpty()

            val shakeAnimation = AnimationUtils.loadAnimation(requireContext(), R.anim.shake)

            if (isPasswordEmpty || isReEnterPasswordEmpty || isEmailEmpty || isLastNameEmpty || isFirstNameEmpty) {
                if (isPasswordEmpty) {
                    passwordInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
                    passwordInputLayout.startAnimation(shakeAnimation)
                } else {
                    passwordInput.setBackgroundResource(R.drawable.long_input_rectangle)
                }

                if (isReEnterPasswordEmpty) {
                    reEnterPasswordInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
                    re_enter_passwordInputLayout.startAnimation(shakeAnimation)
                } else {
                    reEnterPasswordInput.setBackgroundResource(R.drawable.long_input_rectangle)
                }

                if (isEmailEmpty) {
                    emailInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
                    emailInput.startAnimation(shakeAnimation)
                } else {
                    emailInput.setBackgroundResource(R.drawable.long_input_rectangle)
                }

                if (isLastNameEmpty) {
                    lastNameInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
                    lastNameInput.startAnimation(shakeAnimation)
                } else {
                    lastNameInput.setBackgroundResource(R.drawable.long_input_rectangle)
                }

                if (isFirstNameEmpty) {
                    firstNameInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
                    firstNameInput.startAnimation(shakeAnimation)
                } else {
                    firstNameInput.setBackgroundResource(R.drawable.long_input_rectangle)
                }
            } else {
                // Hide the navigation bar
                activity?.findViewById<View>(R.id.bottom_navigation)?.visibility = View.GONE
                // Navigate to the home screen
                findNavController().navigate(R.id.action_signUpFragment_to_homeFragment)
            }
        }


        // Login Button
        loginButton.setOnClickListener {
            // Hide the navigation bar
            activity?.findViewById<View>(R.id.bottom_navigation)?.visibility = View.GONE
            // Navigate to the login screen
            findNavController().navigate(R.id.action_signUpFragment_to_loginFragment)
        }

        return view
        // Inflate the layout for this fragment
//        return inflater.inflate(R.layout.fragment_sign_up, container, false)
    }

    // Validate the passwords
    private fun validatePasswords() {
        val password = passwordInput.text.toString()
        val reEnterPassword = reEnterPasswordInput.text.toString()

        if (password.isNotEmpty() && reEnterPassword.isNotEmpty() && password != reEnterPassword) {
            reEnterPasswordInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
            passwordMismatchText.visibility = View.VISIBLE
        } else {
            reEnterPasswordInput.setBackgroundResource(R.drawable.long_input_rectangle)
            passwordMismatchText.visibility = View.GONE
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
         * @return A new instance of fragment SignUpFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            SignUpFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}