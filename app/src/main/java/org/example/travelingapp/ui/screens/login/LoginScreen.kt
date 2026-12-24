package org.example.travelingapp.ui.screens.login

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import org.example.travelingapp.R
import org.example.travelingapp.ui.components.BrandMarkSize
import org.example.travelingapp.ui.components.TravelBrandMark
import org.example.travelingapp.ui.components.TravelEditorialBlock
import org.example.travelingapp.ui.components.TravelLinkButton
import org.example.travelingapp.ui.components.TravelPrimaryButton
import org.example.travelingapp.ui.components.TravelTextField
import org.example.travelingapp.ui.components.TravelVerticalSpacer
import org.example.travelingapp.ui.testtags.AuthTestTags
import org.example.travelingapp.ui.theme.Dimens
import org.example.travelingapp.ui.theme.TravelingAppTheme

@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    onCreateAccount: () -> Unit,
    onForgotPassword: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                LoginUiEvent.LoggedIn -> onLoggedIn()
                is LoginUiEvent.Error ->
                    Toast.makeText(context, event.message.resolve(context), Toast.LENGTH_SHORT).show()
            }
        }
    }

    LoginContent(
        state = state,
        onUsernameChanged = viewModel::onUsernameChange,
        onPasswordChanged = viewModel::onPasswordChange,
        onLoginClicked = viewModel::submit,
        onForgotPasswordClicked = onForgotPassword,
        onCreateAccountClicked = onCreateAccount
    )
}

@Composable
internal fun LoginContent(
    state: LoginUiState,
    onUsernameChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onLoginClicked: () -> Unit,
    onForgotPasswordClicked: () -> Unit,
    onCreateAccountClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.screenPadding)
            .testTag(AuthTestTags.LOGIN_SCREEN)
    ) {
        Header()

        Spacer(Modifier.padding(top = Dimens.spacingXl))

        TravelEditorialBlock(
            kicker = stringResource(R.string.login_kicker),
            title = stringResource(R.string.login_title),
            accent = stringResource(R.string.login_title_accent),
            sub = stringResource(R.string.login_subtitle)
        )

        Spacer(Modifier.padding(top = Dimens.sectionSpacing))

        TravelTextField(
            value = state.username,
            onValueChange = onUsernameChanged,
            labelRes = R.string.username,
            modifier = Modifier.testTag(AuthTestTags.LOGIN_USERNAME_FIELD)
        )

        TravelVerticalSpacer(Dimens.spacingMd)

        TravelTextField(
            value = state.password,
            onValueChange = onPasswordChanged,
            labelRes = R.string.password,
            isPassword = true,
            keyboardType = KeyboardType.Password,
            modifier = Modifier.testTag(AuthTestTags.LOGIN_PASSWORD_FIELD)
        )

        TravelVerticalSpacer(Dimens.sectionSpacing)

        TravelPrimaryButton(
            textRes = R.string.login_action,
            enabled = state.canLogin,
            trailingArrow = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(AuthTestTags.LOGIN_SUBMIT_BUTTON),
            onClick = onLoginClicked
        )

        TravelVerticalSpacer(Dimens.spacingSm)

        TravelLinkButton(
            textRes = R.string.create_account_text,
            onClick = onCreateAccountClicked,
            modifier = Modifier.testTag(AuthTestTags.LOGIN_CREATE_ACCOUNT_ACTION)
        )

        TravelLinkButton(
            textRes = R.string.forgot_password,
            onClick = onForgotPasswordClicked,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        TravelVerticalSpacer(Dimens.screenBottomPadding)
    }
}

@Composable
private fun Header() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Dimens.spacingMd)
    ) {
        TravelBrandMark(size = BrandMarkSize.Small)
        Text(
            text = "ES",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true, name = "Login - empty")
@Composable
private fun LoginContentEmptyPreview() {
    TravelingAppTheme {
        var state by remember { mutableStateOf(LoginUiState(username = "", password = "")) }
        LoginContent(
            state = state,
            onUsernameChanged = { state = state.copy(username = it) },
            onPasswordChanged = { state = state.copy(password = it) },
            onLoginClicked = {},
            onForgotPasswordClicked = {},
            onCreateAccountClicked = {}
        )
    }
}

@Preview(showBackground = true, name = "Login - filled")
@Composable
private fun LoginContentFilledPreview() {
    TravelingAppTheme {
        var state by remember { mutableStateOf(LoginUiState(username = "isabel.morais", password = "Admin123!")) }
        LoginContent(
            state = state,
            onUsernameChanged = { state = state.copy(username = it) },
            onPasswordChanged = { state = state.copy(password = it) },
            onLoginClicked = {},
            onForgotPasswordClicked = {},
            onCreateAccountClicked = {}
        )
    }
}
