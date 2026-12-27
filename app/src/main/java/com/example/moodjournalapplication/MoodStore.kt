package com.example.moodjournalapplication

import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore

/** Each person's moods live under their own account. firestore.rules enforces this on the server. */
fun moodsOf(user: FirebaseUser): CollectionReference =
    FirebaseFirestore.getInstance().collection("users").document(user.uid).collection("moods")
