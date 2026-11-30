package com.example.artcollection.ui.collection

import androidx.lifecycle.ViewModel
import com.example.artcollection.data.Artwork
import com.example.artcollection.data.mockArtworks

class ListViewModel : ViewModel() {

    val artworks: List<Artwork> = mockArtworks

}