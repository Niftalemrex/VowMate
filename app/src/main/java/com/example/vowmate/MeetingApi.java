package com.example.vowmate;

import retrofit2.Call;
import retrofit2.http.POST;

public interface MeetingApi {
    @POST("/create-meeting")  // Your endpoint here
    Call<MeetingResponse> createMeeting();
}
