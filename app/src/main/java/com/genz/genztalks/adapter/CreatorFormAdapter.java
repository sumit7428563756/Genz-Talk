package com.genz.genztalks.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.Uri;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.genz.genztalks.R;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;


public class CreatorFormAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_HEADER = 0;
    private static final int VIEW_TYPE_QUESTION = 1;
    private static final int VIEW_TYPE_SUBMIT = 2;

    private Context context;

    private OnSubmitClickListener submitListener;

    private OnHeaderActionListener listener;
    private List<String> questionList;
    private List<String> answerList;

    private String submissionFeeText;

    private Uri frontImageUri;
    private Uri backImageUri;
    private Uri selfieVideoUri;

    private String creatorName;
    private String creatorBio;
    private boolean isSubmitting = false;

    public CreatorFormAdapter(
            Context context,
            List<String> questionList,
            String creatorName,
            String creatorBio,
            String submissionFeeText,
            OnHeaderActionListener listener,
            OnSubmitClickListener submitListener
    ) {
        this.context = context;
        this.questionList = questionList;
        this.creatorName = creatorName;
        this.creatorBio = creatorBio;
        this.submissionFeeText = submissionFeeText;
        this.listener = listener;
        this.submitListener = submitListener;

        answerList = new ArrayList<>();
        for (int i = 0; i < questionList.size(); i++) {
            answerList.add("");
        }
    }


    public void setFrontImage(Uri uri) {
        this.frontImageUri = uri;
        notifyItemChanged(0);
    }

    public void setBackImage(Uri uri) {
        this.backImageUri = uri;
        notifyItemChanged(0);
    }

    public void setSelfieVideo(Uri uri) {
        this.selfieVideoUri = uri;
        notifyItemChanged(0);
    }

    public interface OnHeaderActionListener {
        void onFrontClick();

        void onBackClick();

        void onSelfieClick();
    }

    public interface OnSubmitClickListener {
        void onSubmitClick();
    }

    public List<String> getAnswers() {
        return answerList;
    }

    public String getName() {
        return creatorName;
    }

    public String getBio() {
        return creatorBio;
    }

    public Uri getFrontImageUri() {
        return frontImageUri;
    }

    public Uri getBackImageUri() {
        return backImageUri;
    }

    public Uri getSelfieVideoUri() {
        return selfieVideoUri;
    }

    public void setSubmitting(boolean submitting) {
        isSubmitting = submitting;
        notifyItemChanged(questionList.size() + 1);
    }

    @Override
    public int getItemCount() {
        return questionList.size() + 2;
    }

    @Override
    public int getItemViewType(int position) {

        if (position == 0) return VIEW_TYPE_HEADER;
        else if (position == questionList.size() + 1) return VIEW_TYPE_SUBMIT;
        else return VIEW_TYPE_QUESTION;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        LayoutInflater inflater = LayoutInflater.from(context);

        if (viewType == VIEW_TYPE_HEADER) {
            return new HeaderViewHolder(
                    inflater.inflate(R.layout.header_form, parent, false));
        }

        if (viewType == VIEW_TYPE_SUBMIT) {
            return new SubmitViewHolder(
                    inflater.inflate(R.layout.item_form_submit, parent, false));
        }

        return new QuestionViewHolder(
                inflater.inflate(R.layout.item_form_question, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, @SuppressLint("RecyclerView") int position) {

        if (holder instanceof HeaderViewHolder) {

            HeaderViewHolder vh = (HeaderViewHolder) holder;

            // Set existing values first
            if (!TextUtils.isEmpty(creatorName)) {
                vh.tvName.setText(creatorName);
            }

            if (!TextUtils.isEmpty(creatorBio)) {
                vh.tvBio.setText(creatorBio);
            }

// Watcher for name
            vh.tvName.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    creatorName = s.toString().trim();
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });

// Watcher for bio
            vh.tvBio.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    creatorBio = s.toString().trim();
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });

            vh.front.setOnClickListener(v -> listener.onFrontClick());
            vh.back.setOnClickListener(v -> listener.onBackClick());
            vh.selfie.setOnClickListener(v -> listener.onSelfieClick());


            if (frontImageUri != null) {
                vh.frontPreview.setVisibility(View.VISIBLE);
                vh.frontPreview.setImageURI(frontImageUri);
                vh.itemView.findViewById(R.id.camera).setVisibility(View.GONE);
                vh.itemView.findViewById(R.id.tvUpload).setVisibility(View.GONE);
            } else {
                vh.frontPreview.setVisibility(View.GONE);
                vh.itemView.findViewById(R.id.camera).setVisibility(View.VISIBLE);
                vh.itemView.findViewById(R.id.tvUpload).setVisibility(View.VISIBLE);
            }


            if (backImageUri != null) {
                vh.backPreview.setVisibility(View.VISIBLE);
                vh.backPreview.setImageURI(backImageUri);
                vh.itemView.findViewById(R.id.camera1).setVisibility(View.GONE);
                vh.itemView.findViewById(R.id.tvUpload1).setVisibility(View.GONE);
            } else {
                vh.backPreview.setVisibility(View.GONE);
                vh.itemView.findViewById(R.id.camera1).setVisibility(View.VISIBLE);
                vh.itemView.findViewById(R.id.tvUpload1).setVisibility(View.VISIBLE);
            }


            if (selfieVideoUri != null) {
                vh.selfiePreview.setVisibility(View.VISIBLE);
                vh.selfiePreview.setVideoURI(selfieVideoUri);
                vh.selfiePreview.setOnPreparedListener(mp -> {
                    mp.setLooping(true);
                    vh.selfiePreview.start();
                });

                vh.itemView.findViewById(R.id.add).setVisibility(View.GONE);
                vh.itemView.findViewById(R.id.tvUpload2).setVisibility(View.GONE);
            } else {
                vh.selfiePreview.setVisibility(View.GONE);
                vh.itemView.findViewById(R.id.add).setVisibility(View.VISIBLE);
                vh.itemView.findViewById(R.id.tvUpload2).setVisibility(View.VISIBLE);
            }
        }

        if (holder instanceof QuestionViewHolder) {

            int questionPosition = position - 1;
            String question = questionList.get(questionPosition);

            QuestionViewHolder vh = (QuestionViewHolder) holder;

            vh.tvQuestion.setText(questionList.get(position - 1));
            vh.etAnswer.setText(answerList.get(position - 1));

            vh.etAnswer.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {

                    int adapterPosition = holder.getAdapterPosition();

                    if (adapterPosition != RecyclerView.NO_POSITION) {
                        int realPosition = adapterPosition - 1;
                        answerList.set(realPosition, s.toString());
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });

        }

        if (holder instanceof SubmitViewHolder) {

            SubmitViewHolder vh = (SubmitViewHolder) holder;

            vh.fees.setText(submissionFeeText);
            vh.btnSubmit.setEnabled(!isSubmitting);
            vh.btnSubmit.setAlpha(isSubmitting ? 0.75f : 1f);
            vh.btnSubmit.setText(isSubmitting ? "Submitting..." : "Submit Application");

            if (isSubmitting) {
                vh.btnSubmit.setOnClickListener(null);
                return;
            }

            vh.btnSubmit.setOnClickListener(v -> {

                for (String answer : answerList) {
                    if (TextUtils.isEmpty(answer)) {
                        Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show();
                        return;
                    }
                }

                submitListener.onSubmitClick();
            });
        }
    }

    // HEADER
    static class HeaderViewHolder extends RecyclerView.ViewHolder {

        private EditText tvName, tvBio;

        private CardView front, back, selfie;

        private ImageView frontPreview, backPreview;
        private VideoView selfiePreview;


        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.edName);
            tvBio = itemView.findViewById(R.id.edBio);
            front = itemView.findViewById(R.id.front);
            back = itemView.findViewById(R.id.back);
            selfie = itemView.findViewById(R.id.selfie);
            frontPreview = itemView.findViewById(R.id.frontPreview);
            backPreview = itemView.findViewById(R.id.backPreview);
            selfiePreview = itemView.findViewById(R.id.selfiePreview);
        }
    }

    // QUESTION
    static class QuestionViewHolder extends RecyclerView.ViewHolder {

        private TextView tvQuestion;
        private EditText etAnswer;

        public QuestionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvQuestion = itemView.findViewById(R.id.tvQuestion);
            etAnswer = itemView.findViewById(R.id.edAnswer);
        }
    }

    // SUBMIT
    static class SubmitViewHolder extends RecyclerView.ViewHolder {

        private MaterialButton btnSubmit;

        private TextView fees;

        public SubmitViewHolder(@NonNull View itemView) {
            super(itemView);
            btnSubmit = itemView.findViewById(R.id.submit);
            fees = itemView.findViewById(R.id.topText);
        }
    }
}