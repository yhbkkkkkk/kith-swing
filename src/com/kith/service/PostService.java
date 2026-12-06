package com.kith.service;

import com.kith.dao.PostDao;
import com.kith.model.BuddyPost;
import com.kith.model.User;

import java.util.List;

/**
 * 帖子业务服务：发布校验 + 大厅查询
 */
public class PostService {
    private final PostDao postDao = new PostDao();

    /** 帖子类型常量数组，界面下拉框与筛选共用 */
    public static final String[] TYPES = {"MEAL", "STUDY", "SPORT", "GAME", "TRAVEL", "OTHER"};

    /** 类型中文展示名，按下标与 TYPES 对应 */
    public static final String[] TYPE_LABELS = {"干饭", "学习", "运动", "开黑", "出行", "其他"};

    public static String typeLabel(String type) {
        for (int i = 0; i < TYPES.length; i++) {
            if (TYPES[i].equals(type)) {
                return TYPE_LABELS[i];
            }
        }
        return "其他";
    }

    public List<BuddyPost> hall(String type, String keyword) {
        return postDao.findHall(type, keyword);
    }

    public BuddyPost findById(long id) {
        return postDao.findById(id);
    }

    public List<BuddyPost> mine(long ownerId) {
        return postDao.findMine(ownerId);
    }

    /** 发布新帖，返回帖子ID */
    public long publish(User owner, String title, String type, String location,
                        String meetTime, String content, int needCount) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("标题不能为空");
        }
        if (needCount < 2 || needCount > 20) {
            throw new IllegalArgumentException("人数需在 2 到 20 之间");
        }
        BuddyPost post = new BuddyPost();
        post.setOwnerId(owner.getId());
        post.setOwnerNickname(owner.getNickname());
        post.setTitle(title.trim());
        post.setType(type);
        post.setLocation(location);
        post.setMeetTime(meetTime);
        post.setContent(content);
        post.setNeedCount(needCount);
        return postDao.insert(post);
    }

    public void close(long postId) {
        postDao.close(postId);
    }
}
