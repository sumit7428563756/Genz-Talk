package com.genz.genztalks.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Handler;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.genz.genztalks.R;
import com.genz.genztalks.activities.profile.UserProfileActivity;
import com.genz.genztalks.helper.FullScreenMediaActivity;
import com.genz.genztalks.model.data.searchData;
import com.genz.genztalks.network.ApiConstants;
import com.genz.genztalks.utils.local.MessageType;
import com.genz.genztalks.utils.socket.ChatMessage;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.shape.ShapeAppearanceModel;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class   ChatAdapter extends ListAdapter<ChatMessage, RecyclerView.ViewHolder> {


    public static final int TYPE_HEADER = 0;
    private static final int VIEW_SENDER = 1;

    private ChatClickListener listener;
    private static final int VIEW_RECEIVER = 2;

    private static final int VIEW_DATE = 3;
    private int lastAnimatedPosition = -1;

    private static final int VIEW_INCOMING_CALL = 4;


     private  MediaPlayer mediaPlayer;

    List<searchData> list = new ArrayList<>();



    public ChatAdapter() {
        super(DIFF_CALLBACK);
        setHasStableIds(true);
    }


    public interface OnProfileClickListener {
        void onProfileClick(int userId);
    }

    public ChatAdapter(ChatClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
        setHasStableIds(true);
    }


        public interface ChatClickListener {
            void onMediaClick(ChatMessage message);
            void onAudioClick(ChatMessage message);
            void onLocationClick(ChatMessage message);
            void onContactClick(ChatMessage message);

            void onMessageLongClick(ChatMessage message);

            void onCopyMessage(ChatMessage message);

            void onIncomingCallClick(ChatMessage message);
        }


    private static final DiffUtil.ItemCallback<ChatMessage> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<ChatMessage>() {
                @Override
                public boolean areItemsTheSame(@NonNull ChatMessage oldItem, @NonNull ChatMessage newItem) {
                    return oldItem.getMessageId() == newItem.getMessageId();
                }

                @SuppressLint("DiffUtilEquals")
                @Override
                public boolean areContentsTheSame(@NonNull ChatMessage oldItem, @NonNull ChatMessage newItem) {
                    return TextUtils.equals(oldItem.getText(), newItem.getText()) &&
                            TextUtils.equals(oldItem.getTime(), newItem.getTime()) &&
                            TextUtils.equals(oldItem.getMediaUrl(), newItem.getMediaUrl()) &&
                            TextUtils.equals(oldItem.getExtra(), newItem.getExtra()) &&
                            oldItem.getType() == newItem.getType() &&
                            oldItem.isSender() == newItem.isSender() &&
                            TextUtils.equals(oldItem.getStatus(), newItem.getStatus());
                }
            };

    @Override
    public long getItemId(int position) {
        return getItem(position).getMessageId();
    }

    @Override
    public int getItemViewType(int position) {

        ChatMessage message = getItem(position);

        if (message.getType() == MessageType.DATE) {
            return VIEW_DATE;
        }

        if (message.getType() == MessageType.INCOMING_CALL) {
            return VIEW_INCOMING_CALL;
        }

        return message.isSender() ? VIEW_SENDER : VIEW_RECEIVER;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        LayoutInflater inflater = LayoutInflater.from(parent.getContext());

        if (viewType == VIEW_DATE) {
            return new DateVH(inflater.inflate(R.layout.item_chat_date, parent, false));
        }

        if (viewType == VIEW_INCOMING_CALL) {
            return new IncomingCallVH(
                    inflater.inflate(R.layout.item_incoming_call, parent, false)
            );
        }

        if (viewType == VIEW_SENDER) {
            return new ChatVH(inflater.inflate(R.layout.item_chat_sender, parent, false));
        }

        return new ChatVH(inflater.inflate(R.layout.item_chat_receiver, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {

        ChatMessage msg = getItem(position);

        if (holder instanceof DateVH) {
            ((DateVH) holder).bind(msg);
        } else if (holder instanceof IncomingCallVH) {
            ((IncomingCallVH) holder).bind(msg);
        } else {
            ((ChatVH) holder).bind(msg);
        }
    }


    class IncomingCallVH extends RecyclerView.ViewHolder {

        TextView title, subtitle;
        ImageView incomingIcon;
        MaterialButton btnAnswer;

        IncomingCallVH(View itemView) {
            super(itemView);

            title = itemView.findViewById(R.id.tvIncomingTitle);
            subtitle = itemView.findViewById(R.id.tvIncomingSubtitle);
            btnAnswer = itemView.findViewById(R.id.btnAnswer);
            incomingIcon = itemView.findViewById(R.id.incomingIcon);
        }

        void bind(ChatMessage msg) {

            title.setText(msg.getText() != null ? msg.getText() : "Incoming call");
            subtitle.setText("Tap to answer");

            btnAnswer.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onIncomingCallClick(msg);
                }
            });

            // Optional animation (Instagram feel)
            itemView.setAlpha(0f);
            itemView.animate().alpha(1f).setDuration(200).start();
        }
    }

     class ChatVH extends RecyclerView.ViewHolder {

         ConstraintLayout audioLayout;
         CardView profileCard,postCard,callCard;
         MaterialCardView bubbleCard;
         ProgressBar audioProgress;
        TextView tvMessage, tvTime,tvProfileName, tvProfileTime,audioDuration,postUsername, postTime,tvCallTitle, tvCallSubtitle;
        ImageView imgMedia, btnPlay,profileImage,btnAudioPlay,postProfile, postMedia, postPlay,callIcon;

         Handler progressHandler = new Handler();

        ChatVH(@NonNull View itemView) {
            super(itemView);

            tvMessage = itemView.findViewById(R.id.tvMessage);
            tvTime = itemView.findViewById(R.id.tvTime);
            profileCard = itemView.findViewById(R.id.profileCard);
            profileImage = itemView.findViewById(R.id.Profile);
            tvProfileName = itemView.findViewById(R.id.tvProfileName);
            tvProfileTime = itemView.findViewById(R.id.tvProfileTime);
            imgMedia = itemView.findViewById(R.id.imgMedia);
            btnPlay = itemView.findViewById(R.id.btnPlay);
            audioLayout = itemView.findViewById(R.id.voiceLayout);
            btnAudioPlay = itemView.findViewById(R.id.btnVoicePlay);
            audioProgress = itemView.findViewById(R.id.voiceProgress);
            audioDuration = itemView.findViewById(R.id.tvDuration);
            postCard = itemView.findViewById(R.id.postCard);
            postProfile = itemView.findViewById(R.id.postProfile);
            postMedia = itemView.findViewById(R.id.postMedia);
            postPlay = itemView.findViewById(R.id.postPlay);
            postUsername = itemView.findViewById(R.id.postUsername);
            postTime = itemView.findViewById(R.id.postTime);
            callCard = itemView.findViewById(R.id.callCard);
            tvCallTitle = itemView.findViewById(R.id.tvCallTitle);
            tvCallSubtitle = itemView.findViewById(R.id.tvCallSubtitle);
            callIcon = itemView.findViewById(R.id.callIcon);


            MaterialCardView senderBubble = itemView.findViewById(R.id.senderBubble);
            MaterialCardView receiverBubble = itemView.findViewById(R.id.receiverBubble);
            bubbleCard = senderBubble != null ? senderBubble : receiverBubble;

            attachPressFeedback(bubbleCard != null ? bubbleCard : itemView);
        }

        void bind(ChatMessage msg) {

            resetViews();
            applyBubbleGrouping(msg);
            runEntryAnimation();

            tvTime.setText(formatTime(msg.getTime()));



            if (msg.getType() == null) return;

            switch (msg.getType()) {

                case TEXT:
                    showText(msg);
                    break;

                case IMAGE:
                    showImage(msg);
                    break;

                case VIDEO:
                    showVideo(msg);
                    break;
                case AUDIO:
                    showAudio(msg);
                    break;
                case POST:
                    showPost(msg);
                    break;
                case PROFILE:
                    showProfile(msg);
                    break;
                case CALL_LOG:
                    showCallLog(msg);
                    break;
                case INCOMING_CALL:
                    break;
                default:
                    showText(new ChatMessage(
                            msg.isSender(),
                            "Unsupported message",
                            null,
                            null,
                            null,
                            msg.getTime(),
                            MessageType.TEXT,
                            null,
                            msg.getMessageId(),
                            msg.getStatus()
                    ));
                    break;
            }

            setupLongClick(msg);
        }

         private void applyBubbleGrouping(ChatMessage msg) {
             if (bubbleCard == null) return;

             int position = getBindingAdapterPosition();
             if (position == RecyclerView.NO_POSITION) return;

             boolean prevSameSender = false;
             boolean nextSameSender = false;

             if (position > 0) {
                 ChatMessage prev = getItem(position - 1);
                 prevSameSender = prev != null
                         && prev.getType() != MessageType.DATE
                         && prev.isSender() == msg.isSender();
             }

             if (position < getItemCount() - 1) {
                 ChatMessage next = getItem(position + 1);
                 nextSameSender = next != null
                         && next.getType() != MessageType.DATE
                         && next.isSender() == msg.isSender();
             }

             float outerRadius = dpToPx(22f);
             float groupedRadius = dpToPx(14f);
             float topRadius = prevSameSender ? groupedRadius : outerRadius;
             float bottomRadius = nextSameSender ? groupedRadius : outerRadius;

             ShapeAppearanceModel model = bubbleCard.getShapeAppearanceModel()
                     .toBuilder()
                     .setTopLeftCornerSize(topRadius)
                     .setTopRightCornerSize(topRadius)
                     .setBottomLeftCornerSize(bottomRadius)
                     .setBottomRightCornerSize(bottomRadius)
                     .build();

             bubbleCard.setShapeAppearanceModel(model);
         }

         private void runEntryAnimation() {
             int position = getBindingAdapterPosition();
             if (position == RecyclerView.NO_POSITION) return;

             if (position > lastAnimatedPosition) {
                 itemView.setAlpha(0f);
                 itemView.setTranslationY(dpToPx(10f));
                 itemView.animate()
                         .alpha(1f)
                         .translationY(0f)
                         .setDuration(180)
                         .setInterpolator(new DecelerateInterpolator())
                         .start();
                 lastAnimatedPosition = position;
             } else {
                 itemView.setAlpha(1f);
                 itemView.setTranslationY(0f);
             }
         }

         private void attachPressFeedback(View target) {
             if (target == null) return;
             target.setOnTouchListener((v, event) -> {
                 switch (event.getActionMasked()) {
                     case MotionEvent.ACTION_DOWN:
                         v.animate().alpha(0.9f).setDuration(80).start();
                         break;
                     case MotionEvent.ACTION_UP:
                     case MotionEvent.ACTION_CANCEL:
                         v.animate().alpha(1f).setDuration(120).start();
                         break;
                     default:
                         break;
                 }
                 return false;
             });
         }

         private float dpToPx(float dp) {
             return dp * itemView.getResources().getDisplayMetrics().density;
         }

        private void showText(ChatMessage msg) {
            tvMessage.setVisibility(View.VISIBLE);
            tvMessage.setText(msg.getText());
        }

        private void showImage(ChatMessage msg) {

            imgMedia.setVisibility(View.VISIBLE);

            Object data = getMediaSource(itemView.getContext(), msg);

            Glide.with(itemView.getContext())
                    .load(data)
                    .placeholder(R.drawable.logo)
                    .error(R.drawable.logo)
                    .centerCrop()
                    .into(imgMedia);

            imgMedia.setOnClickListener(v -> openFullScreen(msg, false));
        }


         private void showProfile(ChatMessage msg) {

             profileCard.setVisibility(View.VISIBLE);

             tvProfileName.setText(msg.getText());
             tvProfileTime.setText("Shared profile");


             String url = msg.getMediaUrl();

             if (url != null && !url.startsWith("http")) {
                 url = ApiConstants.IMAGE_BASE_URL + url;
             }

             Glide.with(itemView.getContext())
                     .load(url)
                     .placeholder(R.drawable.logo)
                     .error(R.drawable.logo)
                     .circleCrop()
                     .into(profileImage);

             profileCard.setOnClickListener(v -> {
                 try {
                     String extra = msg.getExtra();

                     if (extra == null || extra.isEmpty()) {
                         Toast.makeText(itemView.getContext(), "Invalid profile", Toast.LENGTH_SHORT).show();
                         return;
                     }

                     int userId = Integer.parseInt(extra);

                     Intent intent = new Intent(itemView.getContext(), UserProfileActivity.class);
                     intent.putExtra("USER_ID", userId);
                     itemView.getContext().startActivity(intent);

                 } catch (Exception e) {
                     e.printStackTrace();
                     Toast.makeText(itemView.getContext(), "Error opening profile", Toast.LENGTH_SHORT).show();
                 }
             });

         }


//         private void showIncomingCall(ChatMessage msg) {
//
//             incomingCard.setVisibility(View.VISIBLE);
//
//             tvIncomingTitle.setText("Incoming call");
//             tvIncomingSubtitle.setText("Tap to answer");
//
//             btnAnswer.setVisibility(View.VISIBLE);
//
//             btnAnswer.setOnClickListener(v -> {
//                 if (listener != null) {
//                     listener.onIncomingCallClick(msg);
//                 }
//             });
//         }



         private void showCallLog(ChatMessage msg) {

             callCard.setVisibility(View.VISIBLE);

             try {

                 String content = msg.getText();
                 if (content == null) return;

                 JSONObject obj = new JSONObject(content);

                 String status = obj.optString("status");
                 String callType = obj.optString("call_type");
                 int duration = obj.optInt("duration");

                 boolean isOutgoing = msg.isSender();

                 String title = "";
                 String subtitle = "";

                 String callLabel = "voice".equals(callType) ? "voice call" : "video call";

                 switch (status) {

                     case "completed":

                         if (isOutgoing) {
                             title = "Outgoing " + callLabel;

                             callIcon.setImageResource(R.drawable.outgoing_call);
                         } else {
                             title = "Incoming " + callLabel;

                             callIcon.setImageResource(R.drawable.incomming_call);
                         }

                         subtitle = formatDuration(duration);

                         callIcon.setColorFilter(
                                 itemView.getContext().getColor(R.color.green)
                         );
                         break;


                     case "missed":

                         title = "Missed " + callLabel;

                         subtitle = "";

                         callIcon.setImageResource(R.drawable.missed_call);

                         callIcon.setColorFilter(
                                 itemView.getContext().getColor(R.color.error)
                         );
                         break;


                     case "rejected":

                         title = "Missed voice call";

                         subtitle = "";

                         callIcon.setImageResource(R.drawable.missed_call);

                         callIcon.setColorFilter(
                                 itemView.getContext().getColor(R.color.error)
                         );
                         break;


                     case "canceled":

                         title = "Voice call";

                         subtitle = "No answer";

                         callIcon.setImageResource(R.drawable.missed_call);

                         callIcon.setColorFilter(
                                 itemView.getContext().getColor(R.color.error)
                         );
                         break;

                     case "failed":

                         title = "Voice call";

                         subtitle = "No answer";

                         callIcon.setImageResource(R.drawable.missed_call);

                         callIcon.setColorFilter(
                                 itemView.getContext().getColor(R.color.error)
                         );
                         break;
                 }

                 tvCallTitle.setText(title);
                 tvCallSubtitle.setText(subtitle);

                 if ("video".equals(callType)) {
                     callIcon.setImageResource(R.drawable.video);
                 } else {
                     callIcon.setImageResource(R.drawable.call);
                 }

             } catch (Exception e) {
                 e.printStackTrace();
             }
         }

         private String formatDuration(int seconds) {

             if (seconds <= 0) return "";

             int mins = seconds / 60;
             int secs = seconds % 60;

             return String.format(Locale.getDefault(), "%d:%02d", mins, secs);
         }


         private void showPost(ChatMessage msg){

             postCard.setVisibility(View.VISIBLE);

             // username
             postUsername.setText(msg.getText());

             // time
             postTime.setText(msg.getTime());

             // avatar
             Glide.with(itemView.getContext())
                     .load(msg.getExtra())
                     .placeholder(R.drawable.logo)
                     .error(R.drawable.logo)
                     .circleCrop()
                     .into(postProfile);

             String mediaUrl = getFullUrl(msg.getMediaUrl());

             Glide.with(itemView.getContext())
                     .load(mediaUrl)
                     .placeholder(R.drawable.logo)
                     .error(R.drawable.logo)
                     .centerCrop()
                     .into(postMedia);

             boolean isVideo =
                     mediaUrl != null &&
                             (mediaUrl.contains(".mp4") ||
                                     mediaUrl.contains(".mov") ||
                                     mediaUrl.contains(".mkv"));

             postPlay.setVisibility(isVideo ? View.VISIBLE : View.GONE);

             postMedia.setOnClickListener(v -> {

                 Intent intent = new Intent(
                         itemView.getContext(),
                         FullScreenMediaActivity.class
                 );

                 intent.putExtra("mediaUrl", mediaUrl);
                 intent.putExtra("isVideo", isVideo);

                 itemView.getContext().startActivity(intent);
             });
         }


         public String getFullUrl(String url) {

             if (url == null || url.isEmpty()) return null;

             if (url.startsWith("http") || url.startsWith("content")) {
                 return url;
             }

             return ApiConstants.IMAGE_BASE_URL + url;
         }


         private void showVideo(ChatMessage msg) {

             imgMedia.setVisibility(View.VISIBLE);
             btnPlay.setVisibility(View.VISIBLE);

             String thumb = msg.getThumbnail();

             if (thumb == null || thumb.isEmpty()) {
                 thumb = msg.getMediaUrl();
             }

             Glide.with(itemView.getContext())
                     .load(thumb)
                     .placeholder(R.drawable.logo)
                     .error(R.drawable.logo)
                     .centerCrop()
                     .into(imgMedia);

             imgMedia.setOnClickListener(v -> openFullScreen(msg, true));
             btnPlay.setOnClickListener(v -> openFullScreen(msg, true));
         }

         private String formatTime(String time){

             try{

                 SimpleDateFormat input =
                         new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

                 Date date = input.parse(time);

                 SimpleDateFormat output =
                         new SimpleDateFormat("hh:mm a", Locale.getDefault());

                 return output.format(date);

             }catch (Exception e){
                 e.printStackTrace();
                 return "";
             }
         }


         private void showAudio(ChatMessage msg){

             audioLayout.setVisibility(View.VISIBLE);

             audioDuration.setText(msg.getExtra());

             btnAudioPlay.setOnClickListener(v -> {

                 try {

                     if (mediaPlayer != null) {
                         try {
                             if (mediaPlayer.isPlaying()) {
                                 mediaPlayer.stop();
                             }
                         } catch (Exception ignored) {}

                         mediaPlayer.release();
                         mediaPlayer = null;

                         btnAudioPlay.setImageResource(R.drawable.play_button);
                         audioProgress.setProgress(0);
                         progressHandler.removeCallbacksAndMessages(null);
                         return;
                     }

                     mediaPlayer = new MediaPlayer();

                     if(msg.getLocalUri()!=null)
                         mediaPlayer.setDataSource(itemView.getContext(), msg.getLocalUri());
                     else
                         mediaPlayer.setDataSource(msg.getMediaUrl());

                     mediaPlayer.prepareAsync();

                     mediaPlayer.setOnPreparedListener(mp -> {

                         mediaPlayer.start();

                         btnAudioPlay.setImageResource(R.drawable.pause1);

                         audioProgress.setMax(mediaPlayer.getDuration());

                         updateProgress();

                     });

                     mediaPlayer.setOnCompletionListener(mp -> {

                         btnAudioPlay.setImageResource(R.drawable.play_button);
                         audioProgress.setProgress(0);

                         progressHandler.removeCallbacksAndMessages(null);


                         mp.release();

                         if (mediaPlayer == mp) {
                             mediaPlayer = null;
                         }

                     });

                 }catch (Exception e){
                     e.printStackTrace();
                 }

             });
         }

         private void updateProgress(){

             progressHandler.postDelayed(new Runnable() {
                 @Override
                 public void run() {

                     if(mediaPlayer != null){

                         audioProgress.setProgress(mediaPlayer.getCurrentPosition());

                         progressHandler.postDelayed(this,200);
                     }

                 }
             },200);
         }

        private void openFullScreen(ChatMessage msg, boolean isVideo) {

            String url = msg.getMediaUrl();

            if (msg.getLocalUri() != null) {
                url = msg.getLocalUri().toString();
            }

            Intent intent = new Intent(itemView.getContext(), FullScreenMediaActivity.class);
            intent.putExtra("mediaUrl", url);
            intent.putExtra("isVideo", isVideo);
            itemView.getContext().startActivity(intent);
        }

        private Object getMediaSource(Context context, ChatMessage msg) {

            if (msg.getLocalUri() != null) {
                return msg.getLocalUri();
            }

            if (!TextUtils.isEmpty(msg.getMediaUrl())) {

                String url = msg.getMediaUrl();


                if (!url.startsWith("http") && !url.startsWith("content")) {
                    url = ApiConstants.IMAGE_BASE_URL + url;
                }

                return url;
            }

            return null;
        }

        private void resetViews() {
            tvMessage.setVisibility(View.GONE);
            imgMedia.setVisibility(View.GONE);
            btnPlay.setVisibility(View.GONE);
            profileCard.setVisibility(View.GONE);
            audioLayout.setVisibility(View.GONE);
            postCard.setVisibility(View.GONE);
            callCard.setVisibility(View.GONE);
        }

//         private void setupLongClick(ChatMessage msg) {
//
//             View.OnLongClickListener longClickListener = v -> {
//                 v.animate().scaleX(0.98f).scaleY(0.98f).setDuration(70).withEndAction(
//                         () -> v.animate().scaleX(1f).scaleY(1f).setDuration(110).start()
//                 ).start();
//
//                 if (listener != null) {
//
//                     if (msg.isSender()) {
//                         listener.onMessageLongClick(msg);
//                     } else {
//                         Toast.makeText(itemView.getContext(),
//                                 "Can't delete this message",
//                                 Toast.LENGTH_SHORT).show();
//                     }
//                 }
//
//                 return true;
//             };
//
//             // Root
//             itemView.setOnLongClickListener(longClickListener);
//
//             // Text
//             tvMessage.setOnLongClickListener(longClickListener);
//
//             // Media
//             imgMedia.setOnLongClickListener(longClickListener);
//             btnPlay.setOnLongClickListener(longClickListener);
//
//             profileCard.setOnLongClickListener(longClickListener);
//             postCard.setOnLongClickListener(longClickListener);
//             audioLayout.setOnLongClickListener(longClickListener);
//             callCard.setOnLongClickListener(longClickListener);
//
//             // Extra safety
//             profileImage.setOnLongClickListener(longClickListener);
//             postMedia.setOnLongClickListener(longClickListener);
//             btnAudioPlay.setOnLongClickListener(longClickListener);
//         }

         private void setupLongClick(ChatMessage msg) {

             View.OnLongClickListener longClickListener = v -> {

                 v.animate()
                         .scaleX(0.98f)
                         .scaleY(0.98f)
                         .setDuration(70)
                         .withEndAction(() ->
                                 v.animate()
                                         .scaleX(1f)
                                         .scaleY(1f)
                                         .setDuration(110)
                                         .start()
                         ).start();

                 if (listener != null) {

                     // TEXT MESSAGE → SHOW COPY + DELETE
                     if (msg.getType() == MessageType.TEXT) {

                         listener.onCopyMessage(msg);

                     } else {

                         // OTHER MESSAGE TYPES → ONLY DELETE
                         if (msg.isSender()) {

                             listener.onMessageLongClick(msg);

                         } else {

                             Toast.makeText(
                                     itemView.getContext(),
                                     "Can't delete this message",
                                     Toast.LENGTH_SHORT
                             ).show();
                         }
                     }
                 }

                 return true;
             };

             itemView.setOnLongClickListener(longClickListener);

             tvMessage.setOnLongClickListener(longClickListener);

             imgMedia.setOnLongClickListener(longClickListener);

             btnPlay.setOnLongClickListener(longClickListener);

             profileCard.setOnLongClickListener(longClickListener);

             postCard.setOnLongClickListener(longClickListener);

             audioLayout.setOnLongClickListener(longClickListener);

             callCard.setOnLongClickListener(longClickListener);

             profileImage.setOnLongClickListener(longClickListener);

             postMedia.setOnLongClickListener(longClickListener);

             btnAudioPlay.setOnLongClickListener(longClickListener);
         }
    }

    class DateVH extends RecyclerView.ViewHolder {

        TextView tvDate;

        DateVH(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvDateHeader);
        }

        void bind(ChatMessage msg) {
            tvDate.setText(msg.getText());
        }
    }

}
