package com.tps.challenge

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tps.challenge.network.TPSCoroutineService
import com.tps.challenge.network.model.StoreResponse
import kotlinx.coroutines.launch
import javax.inject.Inject

class StoreFeedViewModel @Inject constructor(private val tpsCoroutineService: TPSCoroutineService) : ViewModel() {

    private val storeFeedUIState: MutableLiveData<StoreFeedUIState> = MutableLiveData<StoreFeedUIState>(
        StoreFeedUIState.Loading)

    val storefeedData: LiveData<StoreFeedUIState> = storeFeedUIState

    fun getStoreList(latitude: Double, longitude: Double){
        viewModelScope.launch {
            try{
                val stores = tpsCoroutineService.getStoreFeed(latitude, longitude)
                storeFeedUIState.postValue(StoreFeedUIState.Success(stores))
            }catch (e:Exception){
                storeFeedUIState.postValue(StoreFeedUIState.Error("Unable to fetch stores"))
            }
        }

    }

}

sealed interface StoreFeedUIState{
    object Loading: StoreFeedUIState
    data class Success(val storelist:List<StoreResponse>): StoreFeedUIState
    data class Error(val message:String): StoreFeedUIState
}