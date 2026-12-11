package edu.upc.dsa.shooterandroid;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.ViewHolder> {
    private final List<Member> members;

    public MemberAdapter(List<Member> members) {
        this.members = members;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_member, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Member m = members.get(position);
        holder.textName.setText(m.getName());
        holder.textPoints.setText(m.getPoints() + " puntos");
        Glide.with(holder.itemView.getContext()).load(m.getAvatar()).into(holder.imageAvatar);
    }

    @Override
    public int getItemCount() {
        return members.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageAvatar;
        TextView textName;
        TextView textPoints;

        ViewHolder(View v) {
            super(v);
            imageAvatar = v.findViewById(R.id.imageAvatar);
            textName = v.findViewById(R.id.textName);
            textPoints = v.findViewById(R.id.textPoints);
        }
    }
}
