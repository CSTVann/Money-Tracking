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
import android.view.animation.AnimationUtils
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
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
 * Use the [LoginFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class LoginFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    private lateinit var passwordInput: EditText
    private lateinit var passwordIncorrectWarningText: TextView
    private lateinit var emailInput: EditText
    private lateinit var emailWarningText: TextView
    private lateinit var passwordInputLayout: RelativeLayout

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
        val view = inflater.inflate(R.layout.fragment_login, container, false)

        passwordInput = view.findViewById(R.id.passwordInput)
        passwordIncorrectWarningText = view.findViewById(R.id.passwordIncorrectWarningText)
        emailInput = view.findViewById(R.id.emailInput)
        emailWarningText = view.findViewById(R.id.emailWarningText)
        passwordInputLayout = view.findViewById(R.id.passwordInputLayout)


        val togglePasswordVisibility = view.findViewById<ImageView>(R.id.togglePasswordVisibility)


        // Reset the background of the EditText when the user starts typing
        val resetBackgroundTextWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Reset the background of the EditText that triggered the event
                (view?.findFocus() as? EditText)?.setBackgroundResource(R.drawable.long_input_rectangle)
            }

            override fun afterTextChanged(s: Editable?) {}
        }

        // Add the TextWatcher to the email and password EditTexts
        emailInput.addTextChangedListener(resetBackgroundTextWatcher)
        passwordInput.addTextChangedListener(resetBackgroundTextWatcher)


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


        // Validate the email address
        emailInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                validateEmail()
            }

            override fun afterTextChanged(s: Editable?) {}
        })


        // Validate the password
        passwordInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                validatePassword()
            }

            override fun afterTextChanged(s: Editable?) {}
        })


        //Login Button
        val loginButton = view.findViewById<LinearLayout>(R.id.login_button)
        loginButton.setOnClickListener {

            val isEmailEmpty = emailInput.text.toString().isEmpty()
            val isPasswordEmpty = passwordInput.text.toString().isEmpty()

            val shakeAnimation = AnimationUtils.loadAnimation(requireContext(), R.anim.shake)

            if (isEmailEmpty || isPasswordEmpty) {
                if (isEmailEmpty) {
                    emailInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
                    emailInput.startAnimation(shakeAnimation)
                } else {
                    emailInput.setBackgroundResource(R.drawable.long_input_rectangle)
                }

                if (isPasswordEmpty) {
                    passwordInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
                    passwordInputLayout.startAnimation(shakeAnimation)
                } else {
                    passwordInput.setBackgroundResource(R.drawable.long_input_rectangle)
                }
            } else {
                // Hide the navigation bar
                activity?.findViewById<View>(R.id.bottom_navigation)?.visibility = View.GONE
                // Navigate to the home screen
                findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
            }
        }

        //Sign Up Button
        val signUpButton = view.findViewById<LinearLayout>(R.id.sign_up_button)
        signUpButton.setOnClickListener {
            // Hide the navigation bar
            activity?.findViewById<View>(R.id.bottom_navigation)?.visibility = View.GONE
            // Navigate to the login screen
            findNavController().navigate(R.id.action_loginFragment_to_signUpFragment)
        }

        return view
        // Inflate the layout for this fragment
//        return inflater.inflate(R.layout.fragment_login, container, false)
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


    // Validate the password
    private fun validatePassword() {
        val password = passwordInput.text.toString()
        if (password.isNotEmpty() && password.length < 8) {
            passwordInput.setBackgroundResource(R.drawable.long_input_rectangle_red)
            passwordIncorrectWarningText.visibility = View.VISIBLE
        } else {
            passwordInput.setBackgroundResource(R.drawable.long_input_rectangle)
            passwordIncorrectWarningText.visibility = View.GONE
        }
    }


    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment LoginFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            LoginFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}