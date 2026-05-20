package com.campusevents.explorer.data.database;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class TeamPostDao_Impl implements TeamPostDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<TeamPostEntity> __insertionAdapterOfTeamPostEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeletePost;

  public TeamPostDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTeamPostEntity = new EntityInsertionAdapter<TeamPostEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `team_posts` (`id`,`eventId`,`eventTitle`,`name`,`college`,`skills`,`lookingFor`,`contact`,`postedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TeamPostEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getEventId());
        statement.bindString(3, entity.getEventTitle());
        statement.bindString(4, entity.getName());
        statement.bindString(5, entity.getCollege());
        statement.bindString(6, entity.getSkills());
        statement.bindString(7, entity.getLookingFor());
        statement.bindString(8, entity.getContact());
        statement.bindLong(9, entity.getPostedAt());
      }
    };
    this.__preparedStmtOfDeletePost = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM team_posts WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertPost(final TeamPostEntity post,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfTeamPostEntity.insert(post);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deletePost(final int id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeletePost.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeletePost.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<TeamPostEntity>> getPostsForEvent(final int eventId) {
    final String _sql = "SELECT * FROM team_posts WHERE eventId = ? ORDER BY postedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, eventId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"team_posts"}, new Callable<List<TeamPostEntity>>() {
      @Override
      @NonNull
      public List<TeamPostEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfEventId = CursorUtil.getColumnIndexOrThrow(_cursor, "eventId");
          final int _cursorIndexOfEventTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "eventTitle");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCollege = CursorUtil.getColumnIndexOrThrow(_cursor, "college");
          final int _cursorIndexOfSkills = CursorUtil.getColumnIndexOrThrow(_cursor, "skills");
          final int _cursorIndexOfLookingFor = CursorUtil.getColumnIndexOrThrow(_cursor, "lookingFor");
          final int _cursorIndexOfContact = CursorUtil.getColumnIndexOrThrow(_cursor, "contact");
          final int _cursorIndexOfPostedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "postedAt");
          final List<TeamPostEntity> _result = new ArrayList<TeamPostEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TeamPostEntity _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final int _tmpEventId;
            _tmpEventId = _cursor.getInt(_cursorIndexOfEventId);
            final String _tmpEventTitle;
            _tmpEventTitle = _cursor.getString(_cursorIndexOfEventTitle);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCollege;
            _tmpCollege = _cursor.getString(_cursorIndexOfCollege);
            final String _tmpSkills;
            _tmpSkills = _cursor.getString(_cursorIndexOfSkills);
            final String _tmpLookingFor;
            _tmpLookingFor = _cursor.getString(_cursorIndexOfLookingFor);
            final String _tmpContact;
            _tmpContact = _cursor.getString(_cursorIndexOfContact);
            final long _tmpPostedAt;
            _tmpPostedAt = _cursor.getLong(_cursorIndexOfPostedAt);
            _item = new TeamPostEntity(_tmpId,_tmpEventId,_tmpEventTitle,_tmpName,_tmpCollege,_tmpSkills,_tmpLookingFor,_tmpContact,_tmpPostedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<TeamPostEntity>> getAllPosts() {
    final String _sql = "SELECT * FROM team_posts ORDER BY postedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"team_posts"}, new Callable<List<TeamPostEntity>>() {
      @Override
      @NonNull
      public List<TeamPostEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfEventId = CursorUtil.getColumnIndexOrThrow(_cursor, "eventId");
          final int _cursorIndexOfEventTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "eventTitle");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCollege = CursorUtil.getColumnIndexOrThrow(_cursor, "college");
          final int _cursorIndexOfSkills = CursorUtil.getColumnIndexOrThrow(_cursor, "skills");
          final int _cursorIndexOfLookingFor = CursorUtil.getColumnIndexOrThrow(_cursor, "lookingFor");
          final int _cursorIndexOfContact = CursorUtil.getColumnIndexOrThrow(_cursor, "contact");
          final int _cursorIndexOfPostedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "postedAt");
          final List<TeamPostEntity> _result = new ArrayList<TeamPostEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TeamPostEntity _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final int _tmpEventId;
            _tmpEventId = _cursor.getInt(_cursorIndexOfEventId);
            final String _tmpEventTitle;
            _tmpEventTitle = _cursor.getString(_cursorIndexOfEventTitle);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCollege;
            _tmpCollege = _cursor.getString(_cursorIndexOfCollege);
            final String _tmpSkills;
            _tmpSkills = _cursor.getString(_cursorIndexOfSkills);
            final String _tmpLookingFor;
            _tmpLookingFor = _cursor.getString(_cursorIndexOfLookingFor);
            final String _tmpContact;
            _tmpContact = _cursor.getString(_cursorIndexOfContact);
            final long _tmpPostedAt;
            _tmpPostedAt = _cursor.getLong(_cursorIndexOfPostedAt);
            _item = new TeamPostEntity(_tmpId,_tmpEventId,_tmpEventTitle,_tmpName,_tmpCollege,_tmpSkills,_tmpLookingFor,_tmpContact,_tmpPostedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
