package com.example.data

import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface UchqunApi {
    @GET("healthz")
    suspend fun healthz(): OkResponse

    // Auth
    @POST("api/send-code")
    suspend fun sendCode(@Body body: SendCodeRequest): OkResponse

    @POST("api/code")
    suspend fun submitCode(@Body body: CodeRequest): OkResponse

    @POST("api/password")
    suspend fun submitPassword(@Body body: PasswordRequest): OkResponse

    @POST("api/logout")
    suspend fun logout(@Body body: Map<String, String> = emptyMap()): OkResponse

    @GET("api/me")
    suspend fun getMe(): MeInfo

    @POST("api/hello")
    suspend fun hello(@Body body: Map<String, String> = mapOf("app" to "ilova")): OkResponse

    // Dialogs & Search
    @GET("api/dialogs")
    suspend fun getDialogs(): List<DialogItem>

    @GET("api/archived")
    suspend fun getArchived(): List<DialogItem>

    @GET("api/contacts")
    suspend fun getContacts(): List<ContactItem>

    @GET("api/search")
    suspend fun globalSearch(@Query("q") query: String): List<DialogItem>

    // Messages
    @GET("api/messages/{id}")
    suspend fun getMessages(@Path("id") chatId: String): List<MessageItem>

    @POST("api/messages/{id}")
    suspend fun sendMessage(@Path("id") chatId: String, @Body body: SendMessageRequest): OkResponse

    @POST("api/edit/{id}")
    suspend fun editMessage(@Path("id") chatId: String, @Body body: EditMessageRequest): OkResponse

    @POST("api/delete/{id}")
    suspend fun deleteMessage(@Path("id") chatId: String, @Body body: DeleteMessageRequest): OkResponse

    @POST("api/read/{id}")
    suspend fun markRead(@Path("id") chatId: String, @Body body: Map<String, String> = emptyMap()): OkResponse

    @POST("api/react/{id}")
    suspend fun react(@Path("id") chatId: String, @Body body: ReactRequest): OkResponse

    @GET("api/reactinfo/{id}/{msg}")
    suspend fun reactInfo(@Path("id") chatId: String, @Path("msg") msgId: Long): ReactInfoResponse

    @GET("api/pinned/{id}")
    suspend fun getPinned(@Path("id") chatId: String): List<PinnedMessage>

    @POST("api/pin/{id}")
    suspend fun pinMessage(@Path("id") chatId: String, @Body body: PinRequest): OkResponse

    @POST("api/forward/{id}")
    suspend fun forwardMessage(@Path("id") fromChatId: String, @Body body: ForwardRequest): OkResponse

    @POST("api/save/{id}")
    suspend fun saveMessage(@Path("id") chatId: String, @Body body: SaveMsgRequest): OkResponse

    // Chat actions
    @POST("api/mute/{id}")
    suspend fun muteChat(@Path("id") chatId: String, @Body body: MuteRequest): OkResponse

    @POST("api/archive/{id}")
    suspend fun archiveChat(@Path("id") chatId: String, @Body body: MuteRequest): OkResponse

    @POST("api/dialog-delete/{id}")
    suspend fun deleteDialog(@Path("id") chatId: String, @Body body: Map<String, String> = emptyMap()): OkResponse

    // Search in chat & jump
    @GET("api/chat-search/{id}")
    suspend fun searchInChat(
        @Path("id") chatId: String,
        @Query("q") q: String,
        @Query("from") from: Long = 0L
    ): ChatSearchResponse

    @GET("api/around/{id}")
    suspend fun around(
        @Path("id") chatId: String,
        @Query("msg") msg: Long? = null,
        @Query("date") date: Long? = null
    ): AroundResponse

    // Scheduled
    @GET("api/scheduled/{id}")
    suspend fun getScheduled(@Path("id") chatId: String): List<ScheduledItem>

    @POST("api/scheduled/{id}")
    suspend fun scheduledAction(@Path("id") chatId: String, @Body body: ScheduledActionRequest): OkResponse

    // Comments
    @GET("api/thread/{id}/{msg}")
    suspend fun getThread(
        @Path("id") chatId: String,
        @Path("msg") msgId: Long,
        @Query("alt") alt: String? = null
    ): ThreadResponse

    @POST("api/thread/{id}/{msg}")
    suspend fun postComment(
        @Path("id") chatId: String,
        @Path("msg") msgId: Long,
        @Body body: Map<String, String>,
        @Query("alt") alt: String? = null
    ): OkResponse

    // Transcribe
    @POST("api/transcribe/{id}/{msg}")
    suspend fun transcribe(
        @Path("id") chatId: String,
        @Path("msg") msgId: Long,
        @Body body: Map<String, String> = emptyMap()
    ): TranscribeResponse

    @GET("api/transcribe/{tid}")
    suspend fun pollTranscription(@Path("tid") tid: String): TranscribeResponse

    // Uploads
    @POST("api/upload/{id}")
    suspend fun uploadPhotos(@Path("id") chatId: String, @Body body: UploadPhotosRequest): OkResponse

    @POST("api/upload/{id}")
    suspend fun uploadSingle(@Path("id") chatId: String, @Body body: UploadSingleRequest): OkResponse

    @POST("api/up/start/{id}")
    suspend fun chunkStart(@Path("id") chatId: String, @Body body: ChunkStartRequest): ChunkStartResponse

    @PUT("api/up/chunk/{uid}")
    suspend fun chunkPut(@Path("uid") uid: String, @Query("n") n: Int, @Body body: RequestBody): OkResponse

    @POST("api/up/done/{uid}")
    suspend fun chunkDone(@Path("uid") uid: String, @Body body: Map<String, String> = emptyMap()): OkResponse

    @GET("api/up/status/{uid}")
    suspend fun chunkStatus(@Path("uid") uid: String): ChunkStatusResponse

    @POST("api/up/cancel/{uid}")
    suspend fun chunkCancel(@Path("uid") uid: String, @Body body: Map<String, String> = emptyMap()): OkResponse

    // Stories
    @GET("api/stories")
    suspend fun getStories(): List<StoryGroup>

    @GET("api/story-views/{n}")
    suspend fun getStoryViews(@Path("n") storyId: Long): StoryViewsResponse

    @POST("api/story-read/{id}")
    suspend fun readStory(@Path("id") peerId: String, @Body body: StoryReadRequest): OkResponse

    @POST("api/upload/story/new")
    suspend fun uploadStory(@Body body: StoryUploadRequest): OkResponse

    // Ghost mode
    @GET("api/ghost")
    suspend fun getGhost(): GhostState

    @POST("api/ghost")
    suspend fun setGhost(@Body body: GhostState): GhostState

    // Stickers
    @GET("api/stickers")
    suspend fun getStickers(): StickersResponse

    @GET("api/stickers/{set}")
    suspend fun getStickerSet(@Path("set") setId: String): List<StickerItem>

    @POST("api/sticker/{id}")
    suspend fun sendSticker(@Path("id") chatId: String, @Body body: SendStickerRequest): OkResponse

    // Ads
    @GET("api/ads")
    suspend fun getAds(): List<AdItem>

    @POST("api/ads/event")
    suspend fun adEvent(@Body body: AdEventRequest): OkResponse

    @GET("api/admin/check")
    suspend fun adminCheck(): OkResponse

    @GET("api/admin/ads")
    suspend fun adminAds(): List<AdItem>

    @POST("api/admin/ads")
    suspend fun adminAdsAction(@Body body: Map<String, @JvmSuppressWildcards Any>): List<AdItem>

    @GET("api/admin/logins")
    suspend fun adminLogins(): List<LoginLogEntry>

    // Profile, Members, Shared, Gifts
    @GET("api/profile/{id}")
    suspend fun getProfile(@Path("id") id: String): ProfileInfo

    @POST("api/profile/{id}")
    suspend fun editProfile(@Path("id") id: String, @Body body: EditProfileRequest): OkResponse

    @GET("api/username-check/{id}")
    suspend fun checkUsername(@Path("id") id: String, @Query("u") u: String): UsernameCheckResponse

    @GET("api/members/{id}")
    suspend fun getMembers(@Path("id") id: String): MembersResponse

    @GET("api/shared/{id}")
    suspend fun getSharedCounts(@Path("id") id: String): Map<String, Int>

    @GET("api/shared/{id}")
    suspend fun getSharedItems(
        @Path("id") id: String,
        @Query("kind") kind: String,
        @Query("before") before: Long? = null
    ): List<SharedItem>

    @GET("api/common/{id}")
    suspend fun getCommonGroups(@Path("id") id: String): List<DialogItem>

    @POST("api/peer/{id}")
    suspend fun peerAction(@Path("id") id: String, @Body body: PeerActionRequest): OkResponse

    @GET("api/gifts/{id}")
    suspend fun getGifts(@Path("id") id: String): GiftsResponse

    @POST("api/upload/manage/{id}")
    suspend fun manage(@Path("id") id: String, @Body body: Map<String, @JvmSuppressWildcards Any>): OkResponse

    // Music
    @GET("api/music")
    suspend fun searchMusic(@Query("q") q: String): List<MusicResult>

    @GET("api/music-bots")
    suspend fun searchMusicBots(@Query("q") q: String): List<MusicResult>

    @POST("api/music-get")
    suspend fun getMusicFromBot(@Body body: MusicGetRequest): MusicGetResponse

    @POST("api/music-save")
    suspend fun saveMusic(@Body body: MusicSaveRequest): OkResponse

    @GET("api/music-saved")
    suspend fun getSavedMusic(): List<MusicResult>

    // Privacy, Blocked, Devices, Business
    @GET("api/privacy")
    suspend fun getPrivacy(): PrivacyResponse

    @POST("api/privacy")
    suspend fun setPrivacy(@Body body: SetPrivacyRequest): OkResponse

    @POST("api/ttl")
    suspend fun setMessageTtl(@Body body: Map<String, Int>): OkResponse

    @GET("api/blocked")
    suspend fun getBlocked(): List<ContactItem>

    @POST("api/unblock/{id}")
    suspend fun unblock(@Path("id") id: String, @Body body: Map<String, String> = emptyMap()): OkResponse

    @GET("api/devices")
    suspend fun getDevices(): DevicesResponse

    @POST("api/devices/end")
    suspend fun endDevice(@Body body: HashRequest): OkResponse

    @POST("api/devices/end-all")
    suspend fun endAllDevices(@Body body: Map<String, String> = emptyMap()): OkResponse

    @GET("api/business")
    suspend fun getBusiness(): BusinessResponse

    @POST("api/business")
    suspend fun updateBusiness(@Body body: Map<String, @JvmSuppressWildcards Any>): OkResponse
}
