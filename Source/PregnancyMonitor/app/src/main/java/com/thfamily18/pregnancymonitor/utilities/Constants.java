package com.thfamily18.pregnancymonitor.utilities;

public class Constants {
    public static final int MAX_ADDED_PREGNANCIES = 5;

    public static final String DEVELOPMENT_FILE_NAME = "development.json";
    public static final String GRIMMS_MAERCHEN_1_STORY_FILE_NAME = "grimms_maerchen_1_stories.json";
    public static final String GRIMMS_MAERCHEN_2_STORY_FILE_NAME = "grimms_maerchen_2_stories.json";
    public static final String HANS_CHRISTIAN_ANDERSEN_STORY_FILE_NAME = "hans_christian_andersen_stories.json";
    public static final String LUDWIG_BECHSTEIN_STORY_FILE_NAME = "ludwig_bechstein_stories.json";
    public static final String JOHANN_WILHELM_WOLF_STORY_FILE_NAME = "johann_wilhelm_wolf_stories.json";
    public static final String MUSIC_FILE_DIR = "music/music.json";
    public static final String MUSIC_ASSERT_FOLDER_NAME = "music/";

    public static final String REGEX_DOT = "\\.";
    public static final String REGEX_DASH = "\\:";

    // 280 days
    public static final int DISTANCE_DAYS_LAST_PERIOD_AND_BIRTH_TERM = 280;

    // appointment service
    public static final String ACTION_REMIND_APPOINTMENT = "com.thfamily18.pregnancymonitor.remindappointment";
    public static final String ACTION_NOTIFICATION_CANCEL_CLICK = "com.thfamily18.pregnancymonitor.notificationcancelclick";
    public static final String APPOINTMENT_TIME = "APPOINTMENT_TIME";
    public static final String ALARM_TIME = "ALARM_TIME";

    public static int NOTIFICATION_START_FOREGROUND_ID = 200;
    public static int NOTIFICATION_APPOINTMENT_ID = 201;
    public static int NOTIFICATION_START_FOREGROUND_ID_MUSIC_PLAYER = 202;
    public static int NOTIFICATION_MUSIC_PLAYER_ID = 203;
    // 30s
    public static int VIBRATION_DURATION = 30000;
    public static final int NOTIFICATION_CLICK_REQUEST_CODE = 300;
    public static final int NOTIFICATION_CLICK_CANCEL_REQUEST_CODE = 301;
    // for event clicking music player notification
    public static final String NOTIFICATION_EVENT_CLICK_PLAY_PAUSE = "NOTIFICATION_EVENT_CLICK_PLAY_PAUSE";
    public static final String NOTIFICATION_EVENT_CLICK_NEXT = "NOTIFICATION_EVENT_CLICK_NEXT";
    public static final String NOTIFICATION_EVENT_CLICK_PREV = "NOTIFICATION_EVENT_CLICK_PREV";
    public static final String NOTIFICATION_EVENT_CLICK_CANCEL = "NOTIFICATION_EVENT_CLICK_CANCEL";
    public static final int NOTIFICATION_EVENT_CLICK_MUSIC_PLAYER_REQUEST_CODE = 302;
    // for event clicking music player notification

    public static final int DEFAULT_INT_VALUE = -1;

    public static final String ACTION_MUSIC_PLAYER_SERVICE = "com.thfamily18.pregnancymonitor.actionmusicplayerservice";

    public static final String ACTION_BROADCAST_MUSIC_PLAYER = "ACTION_BROADCAST_MUSIC_PLAYER";
    public static final String EXTRA_NAME_PREPARED = "EXTRA_NAME_PREPARED";
    public static final String EXTRA_NAME_COMPLETED = "EXTRA_NAME_COMPLETED";
    public static final String EXTRA_NAME_NOTIFICATION_CLICK_PLAY_PAUSE = "EXTRA_NAME_NOTIFICATION_CLICK_PLAY_PAUSE";
    public static final String EXTRA_NAME_NOTIFICATION_CLICK_PREV = "EXTRA_NAME_NOTIFICATION_CLICK_PREV";
    public static final String EXTRA_NAME_NOTIFICATION_CLICK_NEXT = "EXTRA_NAME_NOTIFICATION_CLICK_NEXT";
    public static final String EXTRA_NAME_NOTIFICATION_CLICK_CANCEL = "EXTRA_NAME_NOTIFICATION_CLICK_CANCEL";
    public static final String EXTRA_NAME_COMPLETED_UPDATE_NEW_SONG_POSITION = "EXTRA_NAME_COMPLETED_UPDATE_NEW_SONG_POSITION";
    public static final String EXTRA_NAME_TIMER_COUNT_DOWN = "EXTRA_NAME_TIMER_COUNT_DOWN";
    public static final String EXTRA_NAME_COMPLETED_UPDATE_TIMER = "EXTRA_NAME_COMPLETED_UPDATE_TIMER";
}
