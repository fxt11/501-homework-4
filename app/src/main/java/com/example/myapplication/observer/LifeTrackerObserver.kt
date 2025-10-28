package com.example.myapplication.observer

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.example.myapplication.viewmodel.LifeTrackerViewModel

class LifeTrackerObserver(
    private val viewModel: LifeTrackerViewModel
) : DefaultLifecycleObserver {
    
    override fun onCreate(owner: LifecycleOwner) {
        super.onCreate(owner)
        viewModel.addEvent("onCreate")
    }
    
    override fun onStart(owner: LifecycleOwner) {
        super.onStart(owner)
        viewModel.addEvent("onStart")
    }
    
    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        viewModel.addEvent("onResume")
    }
    
    override fun onPause(owner: LifecycleOwner) {
        super.onPause(owner)
        viewModel.addEvent("onPause")
    }
    
    override fun onStop(owner: LifecycleOwner) {
        super.onStop(owner)
        viewModel.addEvent("onStop")
    }
    
    override fun onDestroy(owner: LifecycleOwner) {
        super.onDestroy(owner)
        viewModel.addEvent("onDestroy")
    }
}

