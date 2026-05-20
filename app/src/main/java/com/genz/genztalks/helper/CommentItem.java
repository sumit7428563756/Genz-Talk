package com.genz.genztalks.helper;

import com.genz.genztalks.model.data.getCommentData;
import com.genz.genztalks.model.data.replyData;

import java.util.List;

public class CommentItem {

    public static final int TYPE_COMMENT = 0;
    public static final int TYPE_REPLY = 1;

    public int type;

    public getCommentData comment;
    public replyData reply;

    public boolean isExpanded = false;
    public List<replyData> replies;

    public CommentItem(getCommentData comment) {
        this.type = TYPE_COMMENT;
        this.comment = comment;
    }

    public CommentItem(replyData reply) {
        this.type = TYPE_REPLY;
        this.reply = reply;
    }
}