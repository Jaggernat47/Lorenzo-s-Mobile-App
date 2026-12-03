package com.example.lorenzotestapp;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface ApiAccess {

    // http://messenger.uep.edu.ph/getContacts?studentId=245688
    @GET("getContacts")
    Call<List<Contact>> getContacts(@Query("studentId") String studentId);

    // http://messenger.uep.edu.ph/getmessages?from=01&to=02
    @GET("getmessages")
    Call<List<ServerMessage>> getMessages(@Query("from") String from, @Query("to") String to);

    // http://messenger.uep.edu.ph/sendmessage?from=12345&to=67890&message=hello
    @GET("sendmessage")
    Call<ResponseBody> sendMessage(@Query("from") String from,
                                   @Query("to") String to,
                                   @Query("message") String message);
}
