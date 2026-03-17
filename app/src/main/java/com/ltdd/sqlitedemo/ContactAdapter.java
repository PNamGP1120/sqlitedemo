package com.ltdd.sqlitedemo;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ContactAdapter extends RecyclerView.Adapter<ContactViewHolder> {

    Context context;
    ArrayList<Contact> contactList;
    MyDBHelper dbHelper;

    public ContactAdapter(Context context, ArrayList<Contact> contactList) {
        this.context = context;
        this.contactList = contactList;
        dbHelper = new MyDBHelper(context);
    }

    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.contact_layout, parent, false);
        return new ContactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        Contact contact = contactList.get(position);

        holder.tvName.setText(contact.getName());
        holder.tvPhone.setText(contact.getPhoneNumber());

        holder.imgDelete.setOnClickListener(v -> {
            dbHelper.deleteContact(contact.getId());
            contactList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, contactList.size());
            Toast.makeText(context, "Đã xóa", Toast.LENGTH_SHORT).show();
        });

        holder.imgEdit.setOnClickListener(v -> {
            View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_update_contact, null);

            EditText edtUpdateName = dialogView.findViewById(R.id.edtUpdateName);
            EditText edtUpdatePhone = dialogView.findViewById(R.id.edtUpdatePhone);

            edtUpdateName.setText(contact.getName());
            edtUpdatePhone.setText(contact.getPhoneNumber());

            new AlertDialog.Builder(context)
                    .setTitle("Cập nhật liên hệ")
                    .setView(dialogView)
                    .setPositiveButton("Lưu", (dialog, which) -> {
                        String newName = edtUpdateName.getText().toString().trim();
                        String newPhone = edtUpdatePhone.getText().toString().trim();

                        contact.setName(newName);
                        contact.setPhoneNumber(newPhone);

                        dbHelper.updateContact(contact);
                        notifyItemChanged(position);

                        Toast.makeText(context, "Đã cập nhật", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return contactList.size();
    }

    public void refreshData(ArrayList<Contact> newList) {
        contactList.clear();
        contactList.addAll(newList);
        notifyDataSetChanged();
    }
}