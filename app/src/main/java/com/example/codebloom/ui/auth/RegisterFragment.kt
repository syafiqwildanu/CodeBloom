package com.example.codebloom.ui.auth

import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.codebloom.R
import com.example.codebloom.data.repository.AuthRepository
import com.example.codebloom.databinding.FragmentRegisterBinding
import kotlinx.coroutines.launch

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private lateinit var authRepository: AuthRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        authRepository = AuthRepository(requireContext())

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }
        binding.btnGoToLogin.setOnClickListener { findNavController().navigateUp() }

        val liveValidationWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                binding.tilEmail.error = null
                updateValidationUi()
            }
        }

        binding.etFullName.addTextChangedListener(liveValidationWatcher)
        binding.etEmail.addTextChangedListener(liveValidationWatcher)
        binding.etPassword.addTextChangedListener(liveValidationWatcher)
        binding.etConfirmPassword.addTextChangedListener(liveValidationWatcher)
        updateValidationUi()

        binding.btnRegister.setOnClickListener {
            val name = binding.etFullName.text?.toString()?.trim().orEmpty()
            val email = binding.etEmail.text?.toString()?.trim().orEmpty()
            val password = binding.etPassword.text?.toString().orEmpty()

            binding.btnRegister.isEnabled = false
            viewLifecycleOwner.lifecycleScope.launch {
                val result = authRepository.register(name, email, password)
                if (_binding == null) return@launch

                if (result.isSuccess) {
                    val navOptions = NavOptions.Builder()
                        .setPopUpTo(R.id.loginFragment, true)
                        .build()
                    findNavController().navigate(R.id.homeFragment, null, navOptions)
                } else {
                    binding.btnRegister.isEnabled = true
                    val message = result.exceptionOrNull()?.message ?: "Gagal mendaftar akun"
                    binding.tilEmail.error = message
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun updateValidationUi() {
        val name = binding.etFullName.text?.toString()?.trim().orEmpty()
        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()
        val confirmPassword = binding.etConfirmPassword.text?.toString().orEmpty()

        val nameValid = name.length >= 2
        val emailValid = Patterns.EMAIL_ADDRESS.matcher(email).matches()
        val passwordValid = password.length >= 6 && password == confirmPassword
        val allValid = nameValid && emailValid && passwordValid

        applyChecklistStyle(
            textView = binding.tvCheckName,
            isValid = nameValid,
            validText = getString(R.string.check_name_valid),
            pendingText = getString(R.string.check_name_pending)
        )
        applyChecklistStyle(
            textView = binding.tvCheckEmail,
            isValid = emailValid,
            validText = getString(R.string.check_email_valid),
            pendingText = getString(R.string.check_email_pending)
        )
        applyChecklistStyle(
            textView = binding.tvCheckPassword,
            isValid = passwordValid,
            validText = getString(R.string.check_password_valid),
            pendingText = getString(R.string.check_password_pending)
        )

        val cardBgColor = ContextCompat.getColor(
            requireContext(),
            if (allValid) R.color.brand_mint_soft else R.color.surface_page_bg
        )
        binding.cardValidation.setCardBackgroundColor(cardBgColor)
        binding.btnRegister.isEnabled = allValid
    }

    private fun applyChecklistStyle(
        textView: TextView,
        isValid: Boolean,
        validText: String,
        pendingText: String
    ) {
        textView.text = if (isValid) validText else pendingText
        textView.setTextColor(
            ContextCompat.getColor(
                requireContext(),
                if (isValid) R.color.brand_leaf_green else R.color.text_secondary
            )
        )
        textView.setTypeface(null, if (isValid) Typeface.BOLD else Typeface.NORMAL)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
