package com.example.lorenzotestapp;

import com.google.gson.annotations.SerializedName;

/** One message as returned by /getmessages. */
public class ServerMessage {
    @SerializedName("MessageId")
    public long MessageId;

    @SerializedName("From")
    public String From;

    @SerializedName("To")
    public String To;

    @SerializedName("Content")
    public String Content;

    @SerializedName("TimeStamp")
    public String TimeStamp;
}
