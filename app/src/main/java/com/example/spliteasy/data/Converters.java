package com.example.spliteasy.data;

import androidx.room.TypeConverter;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class Converters {
    private static final Gson gson = new Gson();
    private static final Type STRING_LIST = new TypeToken<List<String>>(){}.getType();

    // List<String> <-> String(JSON)
    @TypeConverter
    public static String fromStringList(List<String> list) {
        return list == null ? null : gson.toJson(list);
    }

    @TypeConverter
    public static List<String> toStringList(String json) {
        if (json == null || json.isEmpty()) return Collections.emptyList();
        return gson.fromJson(json, STRING_LIST);
    }

    // Date <-> Long
    @TypeConverter
    public static Long dateToLong(Date date) {
        return date == null ? null : date.getTime();
    }

    @TypeConverter
    public static Date longToDate(Long value) {
        return value == null ? null : new Date(value);
    }
}
