package com.shaikhaklakh.tummygo.ui.features.auth.signup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shaikhaklakh.tummygo.data.FoodApi
import com.shaikhaklakh.tummygo.data.FoodHubSession
import com.shaikhaklakh.tummygo.data.model.SignUpRequest
import com.shaikhaklakh.tummygo.data.remote.ApiResponse
import com.shaikhaklakh.tummygo.data.remote.safeApiCall
import com.shaikhaklakh.tummygo.ui.features.auth.BaseAuthViewModel
import com.shaikhaklakh.tummygo.ui.features.auth.login.SignInViewModel.SignInEvent
import com.shaikhaklakh.tummygo.ui.features.auth.login.SignInViewModel.SignInNavigationEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.code

@HiltViewModel
class SignUpViewModel @Inject constructor(override val foodApi: FoodApi,
    val session: FoodHubSession): BaseAuthViewModel(foodApi) {


    private val _uiState = MutableStateFlow<SignUpEvent>(SignUpEvent.Nothing)
    val uiState = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<SignUpNavigationEvent>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    private val _email = MutableStateFlow("")
    val email = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password = _password.asStateFlow()

    private val _name = MutableStateFlow("")
    val name = _name.asStateFlow()

    fun onEmailChange(email: String)
    {
        _email.value = email
    }

    fun onPasswordChange(password: String)
    {
        _password.value = password
    }

    fun onNameChange(name: String)
    {
        _name.value = name
    }

    fun onSignUpClick()
    {
        viewModelScope.launch {
            _uiState.value = SignUpEvent.Loading
            try {
                val response = safeApiCall {
                    foodApi.signUp(
                        SignUpRequest(
                            name = name.value,
                            email = email.value,
                            password = password.value
                        )
                    )
                }
                when (response) {
                    is ApiResponse.Success -> {
                        _uiState.value = SignUpEvent.Success
                        session.storeToken(response.data.token)
                        _navigationEvent.emit(SignUpNavigationEvent.NavigateToHome)
                    }

                    else -> {
                        val errr = (response as? ApiResponse.Error)?.code ?: 0
                        error = "Sign In Failed"
                        errorDescription = "Failed to sign up"
                        when (errr) {
                            400 -> {
                                error = "Invalid Credintials"
                                errorDescription = "Please enter correct details."
                            }
                        }
                        _uiState.value = SignUpEvent.Error
                    }
                }


            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = SignUpEvent.Error
            }

        }

    }

    fun onLoginClicked() {
        viewModelScope.launch {
            _navigationEvent.emit(SignUpNavigationEvent.NavigateToLogin)
        }
    }





    override fun loading() {
        viewModelScope.launch {
            _uiState.value = SignUpEvent.Loading
        }
    }

    override fun onGoogleError(msg: String) {
        viewModelScope.launch {
            errorDescription = msg
            error = "Google Sign In Failed"
            _uiState.value = SignUpEvent.Error
        }
    }

    override fun onFacebookError(msg: String) {
        viewModelScope.launch {
            errorDescription = msg
            error = "Facebook Sign In Failed"
            _uiState.value = SignUpEvent.Error
        }
    }

    override fun onSocialLoginSuccess(token: String) {
        viewModelScope.launch {
            session.storeToken(token)
            _uiState.value = SignUpEvent.Success
            _navigationEvent.emit(SignUpNavigationEvent.NavigateToHome)
        }
    }




    sealed class SignUpNavigationEvent{
        object NavigateToLogin : SignUpNavigationEvent()
        object NavigateToHome : SignUpNavigationEvent()
    }

    sealed class SignUpEvent{
        object Nothing: SignUpEvent()
        object Loading : SignUpEvent()
        object Success : SignUpEvent()
        object Error : SignUpEvent()
    }

}