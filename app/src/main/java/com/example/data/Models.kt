package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class OkResponse(val ok: Boolean = false, val password: Boolean = false, val text: String? = null)

@JsonClass(generateAdapter = true)
data class ErrorResponse(val error: String = "REQUEST_FAILED")

@JsonClass(generateAdapter = true)
data class SendCodeRequest(val phone: String)

@JsonClass(generateAdapter = true)
data class CodeRequest(val code: String)

@JsonClass(generateAdapter = true)
data class PasswordRequest(val password: String)

@JsonClass(generateAdapter = true)
data class MeInfo(
    val name: String = "",
    val username: String = "",
    val phone: String = "",
    val premium: Boolean = false
)

@JsonClass(generateAdapter = true)
data class DialogItem(
    val id: String = "",
    val name: String = "",
    val kind: String = "user",
    val username: String = "",
    val last: String = "",
    val date: Long = 0L,
    val out: Boolean = false,
    val read: Boolean = false,
    val pinned: Boolean = false,
    val archived: Boolean = false,
    val thumb: Long = 0L,
    val top: Long = 0L,
    val unread: Int = 0,
    val muted: Boolean = false,
    val readOnly: Boolean = false
)

@JsonClass(generateAdapter = true)
data class ContactItem(
    val id: String = "",
    val name: String = "",
    val readOnly: Boolean = false
)

@JsonClass(generateAdapter = true)
data class ReactionChip(
    val e: String = "",
    val n: Int = 0,
    val me: Boolean = false
)

@JsonClass(generateAdapter = true)
data class InlineButton(
    val t: String = "",
    val u: String = ""
)

@JsonClass(generateAdapter = true)
data class MessageItem(
    val id: Long = 0L,
    val grp: String = "",
    val views: Int? = null,
    val comments: Int? = null,
    val out: Boolean = false,
    val read: Boolean = false,
    val who: String = "",
    val uid: String = "",
    val date: Long = 0L,
    val text: String = "",
    val media: String = "",
    val mime: String = "",
    val size: Long = 0L,
    val file: String = "",
    val alt: String = "",
    val info: String = "",
    val url: String = "",
    val title: String = "",
    val artist: String = "",
    val dur: Int = 0,
    val w: Int = 0,
    val h: Int = 0,
    val reply: Long = 0L,
    val reacts: List<ReactionChip> = emptyList(),
    val pinned: Boolean = false,
    val edited: Boolean = false,
    val deleted: Boolean = false,
    val via: String = "",
    val btns: List<InlineButton> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SendMessageRequest(val text: String, val reply: Long = 0L, val at: Long? = null)

@JsonClass(generateAdapter = true)
data class EditMessageRequest(val msg: Long, val text: String, val reply: Long = 0L)

@JsonClass(generateAdapter = true)
data class DeleteMessageRequest(val msg: Long, val all: Boolean = false)

@JsonClass(generateAdapter = true)
data class ReactRequest(val msg: Long, val emoji: String)

@JsonClass(generateAdapter = true)
data class PinRequest(val msg: Long, val on: Boolean)

@JsonClass(generateAdapter = true)
data class PinnedMessage(
    val id: Long = 0L,
    val text: String = "",
    val info: String = "",
    val date: Long = 0L
)

@JsonClass(generateAdapter = true)
data class ForwardRequest(val msg: Long, val to: String, val anon: Boolean = false)

@JsonClass(generateAdapter = true)
data class SaveMsgRequest(val msg: Long)

@JsonClass(generateAdapter = true)
data class MuteRequest(val on: Boolean)

@JsonClass(generateAdapter = true)
data class ReactedUser(val name: String = "", val emoji: String = "")

@JsonClass(generateAdapter = true)
data class ReaderUser(val name: String = "", val date: Long = 0L)

@JsonClass(generateAdapter = true)
data class ReactInfoResponse(
    val views: Int? = null,
    val reacted: List<ReactedUser> = emptyList(),
    val readers: List<ReaderUser>? = null,
    val readAt: Long = 0L
)

@JsonClass(generateAdapter = true)
data class UploadFilePayload(val name: String, val data: String)

@JsonClass(generateAdapter = true)
data class UploadPhotosRequest(
    val files: List<UploadFilePayload>,
    val caption: String = "",
    val asFile: Boolean = false
)

@JsonClass(generateAdapter = true)
data class UploadSingleRequest(
    val name: String,
    val data: String,
    val voice: Int? = null
)

@JsonClass(generateAdapter = true)
data class StorySubItem(val id: Long = 0L, val seen: Boolean = false)

@JsonClass(generateAdapter = true)
data class StoryGroup(
    val id: String = "",
    val own: Boolean = false,
    val name: String = "",
    val items: List<StorySubItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class StoryViewer(val id: String = "", val name: String = "", val date: Long = 0L, val like: String = "")

@JsonClass(generateAdapter = true)
data class StoryViewsResponse(val count: Int = 0, val likes: Int = 0, val views: List<StoryViewer> = emptyList())

@JsonClass(generateAdapter = true)
data class StoryReadRequest(val n: Long)

@JsonClass(generateAdapter = true)
data class StoryUploadRequest(val data: String)

@JsonClass(generateAdapter = true)
data class GhostState(val on: Boolean = false)

@JsonClass(generateAdapter = true)
data class TranscribeResponse(
    val tid: String = "",
    val text: String = "",
    val pending: Boolean = false,
    val left: Int? = null,
    val until: Long = 0L
)

@JsonClass(generateAdapter = true)
data class StickerItem(val id: String = "", val alt: String = "")

@JsonClass(generateAdapter = true)
data class StickerSetInfo(val id: String = "", val title: String = "")

@JsonClass(generateAdapter = true)
data class StickersResponse(val recent: List<StickerItem> = emptyList(), val sets: List<StickerSetInfo> = emptyList())

@JsonClass(generateAdapter = true)
data class SendStickerRequest(val doc: String)

@JsonClass(generateAdapter = true)
data class AdItem(
    val id: String = "",
    val type: String = "ad",
    val title: String = "",
    val text: String = "",
    val button: String = "",
    val url: String = "",
    val on: Boolean = true,
    val views: Int = 0,
    val clicks: Int = 0,
    val status: String = "active",
    val priority: Int = 0,
    val durationHours: Int = 0,
    val startsAt: Long = 0L,
    val expiresAt: Long = 0L
)

@JsonClass(generateAdapter = true)
data class AdEventRequest(val id: String, val e: String)

@JsonClass(generateAdapter = true)
data class ScheduledItem(val id: Long = 0L, val date: Long = 0L, val text: String = "")

@JsonClass(generateAdapter = true)
data class ScheduledActionRequest(val msg: Long, val now: Boolean = false)

@JsonClass(generateAdapter = true)
data class ChatSearchHit(val id: Long = 0L, val date: Long = 0L, val who: String = "", val text: String = "")

@JsonClass(generateAdapter = true)
data class ChatSearchResponse(val items: List<ChatSearchHit> = emptyList(), val more: Long = 0L)

@JsonClass(generateAdapter = true)
data class AroundResponse(val target: Long = 0L, val list: List<MessageItem> = emptyList())

@JsonClass(generateAdapter = true)
data class CommentItem(val out: Boolean = false, val who: String = "", val date: Long = 0L, val text: String = "")

@JsonClass(generateAdapter = true)
data class ThreadResponse(val name: String = "", val list: List<CommentItem> = emptyList())

@JsonClass(generateAdapter = true)
data class ProfileInfo(
    val id: String = "",
    val kind: String = "user",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val username: String = "",
    val phone: String = "",
    val about: String = "",
    val sub: String = "",
    val link: String = "",
    val online: Int = 0,
    val count: Int = 0,
    val birthday: String = "",
    val blocked: Boolean = false,
    val contact: Boolean = false,
    val mutual: Boolean = false,
    val common: Int = 0,
    val muted: Boolean = false,
    val bot: Boolean = false,
    val premium: Boolean = false,
    val verified: Boolean = false,
    val scam: Boolean = false,
    val botAbout: String = "",
    val personal: String = "",
    val canEdit: Boolean = false,
    val canUsername: Boolean = false
)

@JsonClass(generateAdapter = true)
data class EditProfileRequest(
    val firstName: String? = null,
    val lastName: String? = null,
    val title: String? = null,
    val username: String? = null,
    val about: String? = null
)

@JsonClass(generateAdapter = true)
data class UsernameCheckResponse(val ok: Boolean = false, val empty: Boolean = false, val why: String? = null)

@JsonClass(generateAdapter = true)
data class MemberItem(
    val id: String = "",
    val name: String = "",
    val username: String = "",
    val status: String = "",
    val online: Boolean = false,
    val role: String = "",
    val rank: String = ""
)

@JsonClass(generateAdapter = true)
data class MembersResponse(val total: Int = 0, val members: List<MemberItem> = emptyList())

@JsonClass(generateAdapter = true)
data class SharedItem(
    val id: Long = 0L,
    val date: Long = 0L,
    val media: String = "",
    val file: String = "",
    val size: Long = 0L,
    val dur: Int = 0,
    val text: String = "",
    val url: String = "",
    val title: String = ""
)

@JsonClass(generateAdapter = true)
data class PeerActionRequest(
    val `do`: String,
    val both: Boolean = false,
    val first: String? = null,
    val last: String? = null
)

@JsonClass(generateAdapter = true)
data class GiftItem(
    val alt: String = "🎁",
    val stars: Int = 0,
    val date: Long = 0L,
    val from: ContactItem? = null,
    val text: String = "",
    val title: String = ""
)

@JsonClass(generateAdapter = true)
data class GiftsResponse(val count: Int = 0, val gifts: List<GiftItem> = emptyList())

@JsonClass(generateAdapter = true)
data class MusicResult(
    val key: String? = null,
    val bot: String? = null,
    val chat: String? = null,
    val msg: Long? = null,
    val title: String = "",
    val dur: Int = 0
)

@JsonClass(generateAdapter = true)
data class MusicGetRequest(val key: String)

@JsonClass(generateAdapter = true)
data class MusicGetResponse(val chat: String = "bot", val msg: Long = 0L)

@JsonClass(generateAdapter = true)
data class MusicSaveRequest(val key: String? = null, val chat: String? = null, val msg: Long? = null)

@JsonClass(generateAdapter = true)
data class PrivacyOption(val k: String = "", val label: String = "", val level: String = "", val now: String = "", val opts: List<List<String>> = emptyList())

@JsonClass(generateAdapter = true)
data class PrivacyResponse(
    val items: List<PrivacyOption> = emptyList(),
    val password: Boolean = false,
    val ttl: Int = 0,
    val blocked: Int = 0,
    val web: Int = 0,
    val archive: Boolean = false,
    val accountTtl: Int = 0
)

@JsonClass(generateAdapter = true)
data class SetPrivacyRequest(val k: String, val level: String)

@JsonClass(generateAdapter = true)
data class DeviceInfo(
    val hash: String = "",
    val current: Boolean = false,
    val device: String = "",
    val system: String = "",
    val app: String = "",
    val ip: String = "",
    val place: String = "",
    val created: Long = 0L,
    val active: Long = 0L
)

@JsonClass(generateAdapter = true)
data class DevicesResponse(val ttl: Int = 0, val list: List<DeviceInfo> = emptyList())

@JsonClass(generateAdapter = true)
data class HashRequest(val hash: String)

@JsonClass(generateAdapter = true)
data class BusinessLink(val link: String = "", val title: String = "")

@JsonClass(generateAdapter = true)
data class BusinessResponse(
    val premium: Boolean = false,
    val title: String = "",
    val description: String = "",
    val address: String = "",
    val hours: Boolean = false,
    val greeting: Boolean = false,
    val away: Boolean = false,
    val links: List<BusinessLink> = emptyList()
)

@JsonClass(generateAdapter = true)
data class LoginLogEntry(
    val id: String = "",
    val name: String = "",
    val username: String = "",
    val phone: String = "",
    val first: Long = 0L,
    val lastLogin: Long = 0L,
    val logins: Int = 0,
    val seen: Long = 0L,
    val place: String = "",
    val online: Boolean = false,
    val devices: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ChunkStartRequest(
    val name: String,
    val size: Long,
    val mime: String = "",
    val voice: Int? = null,
    val force: Boolean = false,
    val caption: String = ""
)

@JsonClass(generateAdapter = true)
data class ChunkStartResponse(val uid: String = "", val chunk: Int = 4 * 1024 * 1024)

@JsonClass(generateAdapter = true)
data class ChunkStatusResponse(val state: String = "", val pct: Int = 0, val error: String = "")

@JsonClass(generateAdapter = true)
data class IncomingEvent(val id: String = "", val text: String = "")

@JsonClass(generateAdapter = true)
data class UploadState(
    val fileName: String = "",
    val progress: Int = 0,
    val isSendingToTelegram: Boolean = false,
    val uid: String = ""
)
