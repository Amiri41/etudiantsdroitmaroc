package com.etudiantsdroitmaroc.app.data.local;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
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
public final class LocalMessageDao_Impl implements LocalMessageDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<LocalMessage> __insertionAdapterOfLocalMessage;

  private final SharedSQLiteStatement __preparedStmtOfClearThread;

  public LocalMessageDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfLocalMessage = new EntityInsertionAdapter<LocalMessage>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `chat_messages` (`id`,`threadId`,`senderUid`,`text`,`type`,`imageUrl`,`sentAt`,`seen`,`deliveredAt`,`seenAt`,`replyToId`,`replyText`,`pending`,`participantUids`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final LocalMessage entity) {
        if (entity.getId() == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.getId());
        }
        if (entity.getThreadId() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getThreadId());
        }
        if (entity.getSenderUid() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getSenderUid());
        }
        if (entity.getText() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getText());
        }
        if (entity.getType() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getType());
        }
        if (entity.getImageUrl() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getImageUrl());
        }
        statement.bindLong(7, entity.getSentAt());
        final int _tmp = entity.getSeen() ? 1 : 0;
        statement.bindLong(8, _tmp);
        statement.bindLong(9, entity.getDeliveredAt());
        statement.bindLong(10, entity.getSeenAt());
        if (entity.getReplyToId() == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.getReplyToId());
        }
        if (entity.getReplyText() == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.getReplyText());
        }
        final int _tmp_1 = entity.getPending() ? 1 : 0;
        statement.bindLong(13, _tmp_1);
        if (entity.getParticipantUids() == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.getParticipantUids());
        }
      }
    };
    this.__preparedStmtOfClearThread = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM chat_messages WHERE threadId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object upsertAll(final List<LocalMessage> messages,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfLocalMessage.insert(messages);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object clearThread(final String threadId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearThread.acquire();
        int _argIndex = 1;
        if (threadId == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, threadId);
        }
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
          __preparedStmtOfClearThread.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<LocalMessage>> observeThread(final String threadId) {
    final String _sql = "SELECT * FROM chat_messages WHERE threadId = ? ORDER BY sentAt ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (threadId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, threadId);
    }
    return CoroutinesRoom.createFlow(__db, false, new String[] {"chat_messages"}, new Callable<List<LocalMessage>>() {
      @Override
      @NonNull
      public List<LocalMessage> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfThreadId = CursorUtil.getColumnIndexOrThrow(_cursor, "threadId");
          final int _cursorIndexOfSenderUid = CursorUtil.getColumnIndexOrThrow(_cursor, "senderUid");
          final int _cursorIndexOfText = CursorUtil.getColumnIndexOrThrow(_cursor, "text");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfImageUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "imageUrl");
          final int _cursorIndexOfSentAt = CursorUtil.getColumnIndexOrThrow(_cursor, "sentAt");
          final int _cursorIndexOfSeen = CursorUtil.getColumnIndexOrThrow(_cursor, "seen");
          final int _cursorIndexOfDeliveredAt = CursorUtil.getColumnIndexOrThrow(_cursor, "deliveredAt");
          final int _cursorIndexOfSeenAt = CursorUtil.getColumnIndexOrThrow(_cursor, "seenAt");
          final int _cursorIndexOfReplyToId = CursorUtil.getColumnIndexOrThrow(_cursor, "replyToId");
          final int _cursorIndexOfReplyText = CursorUtil.getColumnIndexOrThrow(_cursor, "replyText");
          final int _cursorIndexOfPending = CursorUtil.getColumnIndexOrThrow(_cursor, "pending");
          final int _cursorIndexOfParticipantUids = CursorUtil.getColumnIndexOrThrow(_cursor, "participantUids");
          final List<LocalMessage> _result = new ArrayList<LocalMessage>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final LocalMessage _item;
            final String _tmpId;
            if (_cursor.isNull(_cursorIndexOfId)) {
              _tmpId = null;
            } else {
              _tmpId = _cursor.getString(_cursorIndexOfId);
            }
            final String _tmpThreadId;
            if (_cursor.isNull(_cursorIndexOfThreadId)) {
              _tmpThreadId = null;
            } else {
              _tmpThreadId = _cursor.getString(_cursorIndexOfThreadId);
            }
            final String _tmpSenderUid;
            if (_cursor.isNull(_cursorIndexOfSenderUid)) {
              _tmpSenderUid = null;
            } else {
              _tmpSenderUid = _cursor.getString(_cursorIndexOfSenderUid);
            }
            final String _tmpText;
            if (_cursor.isNull(_cursorIndexOfText)) {
              _tmpText = null;
            } else {
              _tmpText = _cursor.getString(_cursorIndexOfText);
            }
            final String _tmpType;
            if (_cursor.isNull(_cursorIndexOfType)) {
              _tmpType = null;
            } else {
              _tmpType = _cursor.getString(_cursorIndexOfType);
            }
            final String _tmpImageUrl;
            if (_cursor.isNull(_cursorIndexOfImageUrl)) {
              _tmpImageUrl = null;
            } else {
              _tmpImageUrl = _cursor.getString(_cursorIndexOfImageUrl);
            }
            final long _tmpSentAt;
            _tmpSentAt = _cursor.getLong(_cursorIndexOfSentAt);
            final boolean _tmpSeen;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfSeen);
            _tmpSeen = _tmp != 0;
            final long _tmpDeliveredAt;
            _tmpDeliveredAt = _cursor.getLong(_cursorIndexOfDeliveredAt);
            final long _tmpSeenAt;
            _tmpSeenAt = _cursor.getLong(_cursorIndexOfSeenAt);
            final String _tmpReplyToId;
            if (_cursor.isNull(_cursorIndexOfReplyToId)) {
              _tmpReplyToId = null;
            } else {
              _tmpReplyToId = _cursor.getString(_cursorIndexOfReplyToId);
            }
            final String _tmpReplyText;
            if (_cursor.isNull(_cursorIndexOfReplyText)) {
              _tmpReplyText = null;
            } else {
              _tmpReplyText = _cursor.getString(_cursorIndexOfReplyText);
            }
            final boolean _tmpPending;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfPending);
            _tmpPending = _tmp_1 != 0;
            final String _tmpParticipantUids;
            if (_cursor.isNull(_cursorIndexOfParticipantUids)) {
              _tmpParticipantUids = null;
            } else {
              _tmpParticipantUids = _cursor.getString(_cursorIndexOfParticipantUids);
            }
            _item = new LocalMessage(_tmpId,_tmpThreadId,_tmpSenderUid,_tmpText,_tmpType,_tmpImageUrl,_tmpSentAt,_tmpSeen,_tmpDeliveredAt,_tmpSeenAt,_tmpReplyToId,_tmpReplyText,_tmpPending,_tmpParticipantUids);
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
  public Object deleteFailedPending(final String threadId, final List<String> confirmedIds,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
        _stringBuilder.append("DELETE FROM chat_messages WHERE threadId = ");
        _stringBuilder.append("?");
        _stringBuilder.append(" AND pending = 1 AND id NOT IN (");
        final int _inputSize = confirmedIds.size();
        StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
        _stringBuilder.append(")");
        final String _sql = _stringBuilder.toString();
        final SupportSQLiteStatement _stmt = __db.compileStatement(_sql);
        int _argIndex = 1;
        if (threadId == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, threadId);
        }
        _argIndex = 2;
        for (String _item : confirmedIds) {
          if (_item == null) {
            _stmt.bindNull(_argIndex);
          } else {
            _stmt.bindString(_argIndex, _item);
          }
          _argIndex++;
        }
        __db.beginTransaction();
        try {
          _stmt.executeUpdateDelete();
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteByIds(final List<String> ids, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
        _stringBuilder.append("DELETE FROM chat_messages WHERE id IN (");
        final int _inputSize = ids.size();
        StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
        _stringBuilder.append(")");
        final String _sql = _stringBuilder.toString();
        final SupportSQLiteStatement _stmt = __db.compileStatement(_sql);
        int _argIndex = 1;
        for (String _item : ids) {
          if (_item == null) {
            _stmt.bindNull(_argIndex);
          } else {
            _stmt.bindString(_argIndex, _item);
          }
          _argIndex++;
        }
        __db.beginTransaction();
        try {
          _stmt.executeUpdateDelete();
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
