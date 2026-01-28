package com.thfamily18.pregnancymonitor.data.model;

public enum StoryAuthor {
    GRIMMS_MAERCHEN_1(0),
    GRIMMS_MAERCHEN_2(1),
    HANS_CHRISTIAN_ANDERSEN(2),
    LUDWIG_BECHSTEIN(3),
    JOHANN_WILHELM_WOLF(4);

    private int mAuthorOrder;
    StoryAuthor(int i) {
        mAuthorOrder = i;
    }

}
