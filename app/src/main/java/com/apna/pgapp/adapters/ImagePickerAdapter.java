package com.apna.pgapp.adapters;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.bumptech.glide.Glide;
import java.util.List;

public class ImagePickerAdapter extends RecyclerView.Adapter<ImagePickerAdapter.ImageViewHolder> {

    private Context context;
    private List<Uri> imageUris;
    private OnImageRemoveListener removeListener;

    public interface OnImageRemoveListener {
        void onRemove(int position);
    }

    public ImagePickerAdapter(Context context, List<Uri> imageUris, OnImageRemoveListener removeListener) {
        this.context = context;
        this.imageUris = imageUris;
        this.removeListener = removeListener;
    }

    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_picked_image, parent, false);
        return new ImageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {
        Uri uri = imageUris.get(position);
        Glide.with(context).load(uri).into(holder.pickedImage);
        holder.btnRemoveImage.setOnClickListener(v -> {
            if (removeListener != null) removeListener.onRemove(holder.getAdapterPosition());
        });
    }

    @Override
    public int getItemCount() {
        return imageUris.size();
    }

    static class ImageViewHolder extends RecyclerView.ViewHolder {
        ImageView pickedImage;
        View btnRemoveImage;

        public ImageViewHolder(@NonNull View itemView) {
            super(itemView);
            pickedImage = itemView.findViewById(R.id.pickedImage);
            btnRemoveImage = itemView.findViewById(R.id.btnRemoveImage);
        }
    }
}
