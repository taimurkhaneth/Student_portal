package com.szabist.studentcard;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * RecyclerView adapter for displaying REST API notices with PUT, PATCH, and DELETE actions.
 */
public class NoticeAdapter extends RecyclerView.Adapter<NoticeAdapter.NoticeViewHolder> {

    public interface NoticeActionListener {
        void onPutNotice(ApiNotice notice, int position);
        void onPatchNotice(ApiNotice notice, int position);
        void onDeleteNotice(ApiNotice notice, int position);
    }

    private final List<ApiNotice> notices;
    private final NoticeActionListener listener;

    public NoticeAdapter(List<ApiNotice> notices, NoticeActionListener listener) {
        this.notices = notices;
        this.listener = listener;
    }

    @NonNull
    @Override
    public NoticeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notice, parent, false);
        return new NoticeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoticeViewHolder holder, int position) {
        ApiNotice notice = notices.get(position);
        holder.tvId.setText("ID #" + notice.getId());
        holder.tvUser.setText("User " + notice.getUserId());
        holder.tvTitle.setText(notice.getTitle());
        holder.tvBody.setText(notice.getBody());

        holder.btnPut.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) listener.onPutNotice(notices.get(pos), pos);
        });
        holder.btnPatch.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) listener.onPatchNotice(notices.get(pos), pos);
        });
        holder.btnDelete.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) listener.onDeleteNotice(notices.get(pos), pos);
        });
    }

    @Override
    public int getItemCount() {
        return notices.size();
    }

    static class NoticeViewHolder extends RecyclerView.ViewHolder {
        final TextView tvId, tvUser, tvTitle, tvBody;
        final Button btnPut, btnPatch, btnDelete;

        NoticeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tvNoticeId);
            tvUser = itemView.findViewById(R.id.tvNoticeUser);
            tvTitle = itemView.findViewById(R.id.tvNoticeTitle);
            tvBody = itemView.findViewById(R.id.tvNoticeBody);
            btnPut = itemView.findViewById(R.id.btnPutNotice);
            btnPatch = itemView.findViewById(R.id.btnPatchNotice);
            btnDelete = itemView.findViewById(R.id.btnDeleteNotice);
        }
    }
}
