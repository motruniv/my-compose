package com.example.mycompose.component_research.ui.home_screen

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Drafts
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.example.mycompose.R

@Composable
fun NavigationBarShowcase() {
    var selectedDestination: NavDestination by remember {
        mutableStateOf(NavDestination.Inbox)
    }

    NavigationBar(modifier = Modifier.fillMaxWidth()) {
        NavDestination.values().forEach { destination ->
            NavigationBarItem(
                selected = selectedDestination == destination,
                onClick = { selectedDestination = destination },
                icon = {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = stringResource(destination.labelRes)
                    )
                }
            )
        }
    }
}

enum class NavDestination(
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    Inbox(R.string.tab_inbox, Icons.Default.Inbox),
    Drafts(R.string.tab_drafts, Icons.Default.Drafts),
    Sent(R.string.tab_sent, Icons.Default.Send),
    Spam(R.string.tab_spam, Icons.Default.Report),
}
