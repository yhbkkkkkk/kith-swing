package com.kith.service;

import com.kith.dao.ApplyDao;
import com.kith.dao.DBUtil;
import com.kith.dao.PostDao;
import com.kith.model.Apply;
import com.kith.model.BuddyPost;
import com.kith.model.User;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 申请业务服务：申请、同意、拒绝
 * 同意操作使用 JDBC 事务保证“状态更新 + 名额扣减”同时成功或同时失败
 */
public class ApplyService {
    private final ApplyDao applyDao = new ApplyDao();
    private final PostDao postDao = new PostDao();

    /** 提交申请 */
    public void apply(User user, long postId, String message) {
        BuddyPost post = postDao.findById(postId);
        if (post == null) {
            throw new IllegalArgumentException("帖子不存在或已删除");
        }
        if (post.getOwnerId() == user.getId()) {
            throw new IllegalArgumentException("不能给自己的帖子提交申请");
        }
        if (post.isFull()) {
            throw new IllegalArgumentException("名额已满，来晚了一步");
        }
        Apply apply = new Apply();
        apply.setPostId(postId);
        apply.setUserId(user.getId());
        apply.setUserNickname(user.getNickname());
        apply.setMessage(message);
        boolean ok = applyDao.insert(apply);
        if (!ok) {
            throw new IllegalArgumentException("你已经申请过了，等待对方处理即可");
        }
    }

    /** 同意申请：事务 + 乐观锁 */
    public void accept(long applyId) {
        Apply apply = applyDao.findById(applyId);
        if (apply == null) {
            throw new IllegalArgumentException("申请不存在");
        }
        if (!"PENDING".equals(apply.getStatus())) {
            throw new IllegalArgumentException("该申请已经处理过了");
        }
        BuddyPost post = postDao.findById(apply.getPostId());
        if (post == null) {
            throw new IllegalArgumentException("帖子不存在");
        }
        if (post.isFull()) {
            applyDao.updateStatus(applyId, "REJECTED");
            throw new IllegalArgumentException("名额已满，该申请已自动拒绝");
        }

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 乐观锁更新名额，失败说明并发情况下被别人抢先
            boolean cas = postDao.increaseJoinedCas(conn, post.getId(), post.getVersion());
            if (!cas) {
                conn.rollback();
                throw new IllegalArgumentException("手慢了一步，最后一个名额刚被别人抢走");
            }
            applyDao.updateStatus(conn, applyId, "ACCEPTED");
            postDao.markFullIfNeeded(conn, post.getId());

            conn.commit();
        } catch (SQLException e) {
            rollbackQuiet(conn);
            throw new RuntimeException("同意申请失败：" + e.getMessage(), e);
        } catch (RuntimeException e) {
            rollbackQuiet(conn);
            throw e;
        } finally {
            restoreConn(conn);
        }
    }

    /** 拒绝申请 */
    public void reject(long applyId) {
        Apply apply = applyDao.findById(applyId);
        if (apply == null) {
            throw new IllegalArgumentException("申请不存在");
        }
        if (!"PENDING".equals(apply.getStatus())) {
            throw new IllegalArgumentException("该申请已经处理过了");
        }
        applyDao.updateStatus(applyId, "REJECTED");
    }

    public List<Apply> postApplies(long postId) {
        return applyDao.findByPost(postId);
    }

    public List<Apply> myApplies(long userId) {
        return applyDao.findByUser(userId);
    }

    private void rollbackQuiet(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void restoreConn(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
