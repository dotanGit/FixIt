package com.example.fixit.base

import com.example.fixit.model.comment.Comment
import com.example.fixit.model.post.Post
import com.example.fixit.model.user.User

typealias PostsCompletion = (List<Post>) -> Unit
typealias PostCompletion = (Post?) -> Unit
typealias CommentsCompletion = (List<Comment>) -> Unit
typealias UsersCompletion = (List<User>) -> Unit
typealias UserProfileCompletion = (User?) -> Unit
typealias AuthCompletion = (Boolean, String?) -> Unit
typealias Completion = () -> Unit