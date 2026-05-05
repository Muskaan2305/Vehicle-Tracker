package com.example.bustrackingpassenger.viewmodel


import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.bustrackingpassenger.data.DriverRepository
import com.example.bustrackingpassenger.model.Driver

class DriverViewModel : ViewModel() {

    private val repository = DriverRepository()

    private val _driver = MutableLiveData<Driver>()
    val driver: LiveData<Driver> = _driver

    fun loadDriver(driverId: String) {
        repository.getDriver(
            driverId,
            onSuccess = {
                _driver.value = it
            },
            onFailure = {
                // Handle error later
            }
        )
    }
}
