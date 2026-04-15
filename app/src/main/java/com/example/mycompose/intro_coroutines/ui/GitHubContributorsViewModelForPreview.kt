package com.example.mycompose.intro_coroutines.ui

import com.example.mycompose.MyComposeApplication
import com.example.mycompose.intro_coroutines.contributors.Params
import com.example.mycompose.intro_coroutines.contributors.Variant

class GitHubContributorsViewModelForPreview : GitHubContributorsViewModel(MyComposeApplication()) {

    init {
        setParams(Params("qwerty", "kotlin", Variant.CHANNELS))
    }
}