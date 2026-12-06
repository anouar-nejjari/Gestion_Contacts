package com.isga.contacts;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    private ContactDbHelper db;
    private ContactAdapter adapter;
    private TextView txtCount;
    private TextView txtEmpty;
    private String query = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new ContactDbHelper(this);

        txtCount = findViewById(R.id.txtCount);
        txtEmpty = findViewById(R.id.txtEmpty);
        EditText editSearch = findViewById(R.id.editSearch);
        ListView listView = findViewById(R.id.listContacts);
        Button btnAdd = findViewById(R.id.btnAdd);

        adapter = new ContactAdapter(this, new ArrayList<Contact>());
        listView.setAdapter(adapter);
        listView.setEmptyView(txtEmpty);

        // Recherche en temps réel
        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s.toString();
                refresh();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        // Ajouter
        btnAdd.setOnClickListener(v ->
                startActivity(new Intent(this, ContactFormActivity.class)));

        // Modifier (clic)
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Contact c = adapter.getItem(position);
            Intent i = new Intent(this, ContactFormActivity.class);
            i.putExtra(ContactFormActivity.EXTRA_ID, c.getId());
            startActivity(i);
        });

        // Supprimer (clic long)
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            confirmDelete(adapter.getItem(position));
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        List<Contact> contacts = db.search(query);
        adapter.clear();
        adapter.addAll(contacts);
        adapter.notifyDataSetChanged();
        txtCount.setText(getString(R.string.nb_contacts, contacts.size()));
        txtEmpty.setText(query.trim().isEmpty() ? R.string.aucun_contact : R.string.aucun_resultat);
    }

    private void confirmDelete(final Contact c) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.supprimer)
                .setMessage(getString(R.string.confirm_suppression, c.getNomComplet()))
                .setPositiveButton(R.string.supprimer, (d, w) -> {
                    db.delete(c.getId());
                    Toast.makeText(this, R.string.contact_supprime, Toast.LENGTH_SHORT).show();
                    refresh();
                })
                .setNegativeButton(R.string.annuler, null)
                .show();
    }

    // ---------- Adapter ----------
    private static class ContactAdapter extends ArrayAdapter<Contact> {
        ContactAdapter(Context context, List<Contact> data) {
            super(context, 0, data);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext())
                        .inflate(R.layout.item_contact, parent, false);
            }
            Contact c = getItem(position);
            ((TextView) convertView.findViewById(R.id.txtNomComplet)).setText(c.getNomComplet());
            ((TextView) convertView.findViewById(R.id.txtTelephone)).setText(c.getTelephone());
            return convertView;
        }
    }
}
