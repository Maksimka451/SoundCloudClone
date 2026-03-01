package com.example.soundcloudclone.ui.Models.PlayerViewModel

data class TrackUiModel(
    var id: String,
    var title: String,
    var artist: String,
    var audioUrl: String,
    var coverUrl: String,
    var isLiked: Boolean
)