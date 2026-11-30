package com.example.artcollection.ui.details

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.artcollection.data.Artwork
import com.example.artcollection.data.mockArtworks

class DetailViewModel : ViewModel() {

    var artwork by mutableStateOf<Artwork?>(null)
        private set

    fun loadArtwork(artworkId: Int) {
        artwork = mockArtworks.find { it.id == artworkId }
    }

}