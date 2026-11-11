package com.example.mycompose.component_research.ui.home_screen

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material.icons.filled.Visibility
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
fun HomeNavigationBar(currentPage: Int = 0, onSelect: ((Int) -> Unit)? = null) {
    var selectedDestination: HomeNavDestination by remember {
        mutableStateOf(HomeNavDestination.entries[currentPage])
    }

    NavigationBar(modifier = Modifier.fillMaxWidth()) {
        HomeNavDestination.entries.forEach { destination ->
            NavigationBarItem(
                selected = selectedDestination == destination,
                onClick = {
                    selectedDestination = destination
                    onSelect?.invoke(selectedDestination.ordinal)
                },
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

enum class HomeNavDestination(
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    View(R.string.view_page, Icons.Default.Visibility),
    Edit(R.string.edit_page, Icons.Default.Edit),
    New1(R.string.image_page, Icons.Default.Image),
    New2(R.string.new_page, Icons.Default.QuestionMark),
}
