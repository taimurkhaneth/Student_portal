package com.szabist.studentcard;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * Demonstrates GET, POST, PUT, PATCH, and DELETE REST API operations using ApiService.
 */
public class RestApiActivity extends AppCompatActivity implements NoticeAdapter.NoticeActionListener {

    private ApiService apiService;
    private ProgressBar progressApi;
    private TextView tvApiStatus, tvApiError;
    private final List<ApiNotice> noticeList = new ArrayList<>();
    private NoticeAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rest_api);

        Toolbar toolbar = findViewById(R.id.toolbarRestApi);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        apiService = new ApiService();
        progressApi = findViewById(R.id.progressApi);
        tvApiStatus = findViewById(R.id.tvApiStatus);
        tvApiError = findViewById(R.id.tvApiError);

        RecyclerView recycler = findViewById(R.id.recyclerNotices);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NoticeAdapter(noticeList, this);
        recycler.setAdapter(adapter);

        Button btnGet = findViewById(R.id.btnApiGet);
        Button btnPost = findViewById(R.id.btnApiPost);

        btnGet.setOnClickListener(v -> fetchNotices());
        btnPost.setOnClickListener(v -> showCreateNoticeDialog());

        fetchNotices();
    }

    private void setLoading(boolean loading) {
        progressApi.setVisibility(loading ? View.VISIBLE : View.GONE);
        if (loading) {
            tvApiError.setVisibility(View.GONE);
        }
    }

    private void fetchNotices() {
        setLoading(true);
        apiService.getNotices(new ApiService.ApiCallback<List<ApiNotice>>() {
            @Override
            public void onSuccess(List<ApiNotice> result, int statusCode) {
                setLoading(false);
                noticeList.clear();
                noticeList.addAll(result);
                adapter.notifyDataSetChanged();
                tvApiStatus.setText("GET /posts -> HTTP " + statusCode + " (" + result.size() + " items)");
            }

            @Override
            public void onError(String message, int statusCode) {
                setLoading(false);
                tvApiError.setVisibility(View.VISIBLE);
                tvApiError.setText("GET Failed: " + message);
            }
        });
    }

    private void showCreateNoticeDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad, pad, pad, 0);

        EditText etTitle = new EditText(this);
        etTitle.setHint("Notice Title");
        EditText etBody = new EditText(this);
        etBody.setHint("Notice Body");
        layout.addView(etTitle);
        layout.addView(etBody);

        new AlertDialog.Builder(this)
                .setTitle("POST New Notice")
                .setView(layout)
                .setPositiveButton("Send POST", (d, w) -> {
                    String title = etTitle.getText().toString().trim();
                    String body = etBody.getText().toString().trim();
                    if (title.isEmpty()) return;

                    setLoading(true);
                    apiService.createNotice(title, body, new ApiService.ApiCallback<ApiNotice>() {
                        @Override
                        public void onSuccess(ApiNotice result, int statusCode) {
                            setLoading(false);
                            noticeList.add(0, result);
                            adapter.notifyItemInserted(0);
                            tvApiStatus.setText("POST /posts -> HTTP " + statusCode + " (Created ID #" + result.getId() + ")");
                            Toast.makeText(RestApiActivity.this, "Created via POST (HTTP " + statusCode + ")", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onError(String message, int statusCode) {
                            setLoading(false);
                            tvApiError.setVisibility(View.VISIBLE);
                            tvApiError.setText("POST Failed: " + message);
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onPutNotice(ApiNotice notice, int position) {
        setLoading(true);
        String newTitle = notice.getTitle() + " [Updated]";
        apiService.updateNoticePut(notice.getId(), newTitle, notice.getBody(), new ApiService.ApiCallback<ApiNotice>() {
            @Override
            public void onSuccess(ApiNotice result, int statusCode) {
                setLoading(false);
                notice.setTitle(result.getTitle());
                adapter.notifyItemChanged(position);
                tvApiStatus.setText("PUT /posts/" + notice.getId() + " -> HTTP " + statusCode);
                Toast.makeText(RestApiActivity.this, "PUT Success (HTTP " + statusCode + ")", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String message, int statusCode) {
                setLoading(false);
                tvApiError.setVisibility(View.VISIBLE);
                tvApiError.setText("PUT Failed: " + message);
            }
        });
    }

    @Override
    public void onPatchNotice(ApiNotice notice, int position) {
        setLoading(true);
        String patchedTitle = "[Urgent] " + notice.getTitle();
        apiService.patchNoticeTitle(notice.getId(), patchedTitle, new ApiService.ApiCallback<ApiNotice>() {
            @Override
            public void onSuccess(ApiNotice result, int statusCode) {
                setLoading(false);
                notice.setTitle(result.getTitle());
                adapter.notifyItemChanged(position);
                tvApiStatus.setText("PATCH /posts/" + notice.getId() + " -> HTTP " + statusCode);
                Toast.makeText(RestApiActivity.this, "PATCH Success (HTTP " + statusCode + ")", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String message, int statusCode) {
                setLoading(false);
                tvApiError.setVisibility(View.VISIBLE);
                tvApiError.setText("PATCH Failed: " + message);
            }
        });
    }

    @Override
    public void onDeleteNotice(ApiNotice notice, int position) {
        setLoading(true);
        apiService.deleteNotice(notice.getId(), new ApiService.ApiCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean result, int statusCode) {
                setLoading(false);
                noticeList.remove(position);
                adapter.notifyItemRemoved(position);
                tvApiStatus.setText("DELETE /posts/" + notice.getId() + " -> HTTP " + statusCode);
                Toast.makeText(RestApiActivity.this, "DELETE Success (HTTP " + statusCode + ")", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String message, int statusCode) {
                setLoading(false);
                tvApiError.setVisibility(View.VISIBLE);
                tvApiError.setText("DELETE Failed: " + message);
            }
        });
    }
}
