package com.example.mycompose.ui.model

import androidx.compose.runtime.Composable
import kotlinx.serialization.Serializable

interface NavMenuItem {

    @Composable
    fun getItemName(): String

    fun getSubmenuItems(): List<NavMenuItem>? = null
}

@Serializable
class NavMenuItemImpl(
    val itemName: String,
    val submenuItemNames: List<String>? = null
) : NavMenuItem {

    @Composable
    override fun getItemName(): String = itemName

    override fun getSubmenuItems(): List<NavMenuItem>? =
        submenuItemNames?.map { NavMenuItemImpl(it) }
}
