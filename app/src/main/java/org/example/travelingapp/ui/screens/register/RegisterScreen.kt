package org.example.travelingapp.ui.screens.register

import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import org.example.travelingapp.R
import org.example.travelingapp.ui.components.TravelCheckbox
import org.example.travelingapp.ui.components.TravelEditorialBlock
import org.example.travelingapp.ui.components.TravelIconButton
import org.example.travelingapp.ui.components.TravelPrimaryButton
import org.example.travelingapp.ui.components.TravelTextField
import org.example.travelingapp.ui.components.TravelVerticalSpacer
import org.example.travelingapp.ui.testtags.AuthTestTags
import org.example.travelingapp.ui.theme.Dimens
import org.example.travelingapp.ui.theme.TravelingAppTheme

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                RegisterUiEvent.Registered -> onNavigateToLogin()
                is RegisterUiEvent.Error ->
                    Toast.makeText(context, event.message.resolve(context), Toast.LENGTH_SHORT).show()
            }
        }
    }

    RegisterContent(
        state = state,
        onBackClicked = onBack,
        onUsernameChanged = viewModel::onUsernameChange,
        onPasswordChanged = viewModel::onPasswordChange,
        onConfirmPasswordChanged = viewModel::onConfirmPasswordChange,
        onTermsChanged = viewModel::onTermsChange,
        onRegisterClicked = viewModel::submit,
        onNavigateToLogin = onNavigateToLogin
    )
}

@Composable
internal fun RegisterContent(
    state: RegisterUiState,
    onBackClicked: () -> Unit,
    onUsernameChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onConfirmPasswordChanged: (String) -> Unit,
    onTermsChanged: (Boolean) -> Unit,
    onRegisterClicked: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.screenPadding)
            .testTag(AuthTestTags.REGISTER_SCREEN)
    ) {
        Header(onBackClicked = onBackClicked)

        Spacer(Modifier.padding(top = Dimens.spacingXl))

        TravelEditorialBlock(
            kicker = stringResource(R.string.register_kicker),
            title = stringResource(R.string.register_title),
            accent = stringResource(R.string.register_title_accent),
            sub = stringResource(R.string.register_subtitle)
        )

        Spacer(Modifier.padding(top = Dimens.sectionSpacing))

        TravelTextField(
            value = state.username,
            onValueChange = onUsernameChanged,
            labelRes = R.string.username,
            modifier = Modifier.testTag(AuthTestTags.REGISTER_NAME_FIELD)
        )

        TravelVerticalSpacer(Dimens.spacingMd)

        TravelTextField(
            value = state.password,
            onValueChange = onPasswordChanged,
            labelRes = R.string.password,
            isPassword = true,
            keyboardType = KeyboardType.Password,
            modifier = Modifier.testTag(AuthTestTags.REGISTER_PASSWORD_FIELD)
        )

        if (state.password.isNotBlank() && !state.isPasswordAccepted) {
            FieldError(R.string.register_password_rules)
        }

        TravelVerticalSpacer(Dimens.spacingMd)

        TravelTextField(
            value = state.confirmPassword,
            onValueChange = onConfirmPasswordChanged,
            labelRes = R.string.confirm_password,
            isPassword = true,
            keyboardType = KeyboardType.Password,
            modifier = Modifier.testTag(AuthTestTags.REGISTER_CONFIRM_PASSWORD_FIELD)
        )

        if (state.confirmPassword.isNotBlank() && !state.passwordsMatch) {
            FieldError(R.string.passwords_dont_match)
        }

        TravelVerticalSpacer(Dimens.spacingLg)

        TermsRow(
            checked = state.acceptedTerms,
            onCheckedChange = onTermsChanged
        )

        TravelVerticalSpacer(Dimens.spacingLg)

        TravelPrimaryButton(
            textRes = R.string.register_action,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(AuthTestTags.REGISTER_SUBMIT_BUTTON),
            enabled = state.canRegister,
            trailingArrow = true,
            onClick = onRegisterClicked
        )

        TravelVerticalSpacer(Dimens.spacingSm)

        Text(
            text = stringResource(R.string.already_have_account),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateToLogin() }
                .padding(vertical = Dimens.spacingSm)
        )

        TravelVerticalSpacer(Dimens.screenBottomPadding)
    }
}

@Composable
private fun FieldError(@StringRes textRes: Int) {
    TravelVerticalSpacer(Dimens.spacingXs)
    Text(
        text = stringResource(textRes),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.error
    )
}

@Composable
private fun Header(onBackClicked: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Dimens.spacingSm)
    ) {
        TravelIconButton(
            iconRes = R.drawable.ic_arrow_back,
            contentDescription = stringResource(R.string.content_description_go_back),
            iconTint = MaterialTheme.colorScheme.onBackground,
            onClick = onBackClicked
        )
        Spacer(Modifier.width(Dimens.spacingSm))
        Text(
            text = stringResource(R.string.register_step_meta),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TermsRow(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSm),
        modifier = Modifier.fillMaxWidth()
    ) {
        TravelCheckbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
        Text(
            text = stringResource(R.string.accept_terms),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Preview(showBackground = true, name = "Register - filled")
@Composable
private fun RegisterContentPreview() {
    TravelingAppTheme {
        var state by remember {
            mutableStateOf(
                RegisterUiState(
                    username = "isabel.morais",
                    password = "Admin123!",
                    confirmPassword = "Admin123!",
                    acceptedTerms = true
                )
            )
        }
        RegisterContent(
            state = state,
            onBackClicked = {},
            onUsernameChanged = { state = state.copy(username = it) },
            onPasswordChanged = { state = state.copy(password = it) },
            onConfirmPasswordChanged = { state = state.copy(confirmPassword = it) },
            onTermsChanged = { state = state.copy(acceptedTerms = it) },
            onRegisterClicked = {},
            onNavigateToLogin = {}
        )
    }
}
