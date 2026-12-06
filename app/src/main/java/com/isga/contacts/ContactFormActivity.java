package com.isga.contacts;


import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class ContactFormActivity extends Activity {

    public static final String EXTRA_ID = "contact_id";

    private ContactDbHelper db;
    private EditText editNom, editPrenom, editTel;
    private long contactId = -1;   // -1 = nouveau contact

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form);

        db = new ContactDbHelper(this);

        TextView txtTitre = findViewById(R.id.txtTitre);
        editNom = findViewById(R.id.editNom);
        editPrenom = findViewById(R.id.editPrenom);
        editTel = findViewById(R.id.editTelephone);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnDelete = findViewById(R.id.btnDelete);
        Button btnCancel = findViewById(R.id.btnCancel);

        contactId = getIntent().getLongExtra(EXTRA_ID, -1);

        if (contactId != -1) {
            // Mode modification
            txtTitre.setText(R.string.modifier_contact);
            btnDelete.setVisibility(View.VISIBLE);
            Contact c = db.getById(contactId);
            if (c != null) {
                editNom.setText(c.getNom());
                editPrenom.setText(c.getPrenom());
                editTel.setText(c.getTelephone());
            }
        } else {
            txtTitre.setText(R.string.nouveau_contact);
        }

        btnSave.setOnClickListener(v -> save());
        btnCancel.setOnClickListener(v -> finish());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void save() {
        String nom = editNom.getText().toString().trim();
        String prenom = editPrenom.getText().toString().trim();
        String tel = editTel.getText().toString().trim();

        if (TextUtils.isEmpty(nom)) {
            editNom.setError(getString(R.string.champ_obligatoire));
            return;
        }
        if (TextUtils.isEmpty(prenom)) {
            editPrenom.setError(getString(R.string.champ_obligatoire));
            return;
        }
        if (TextUtils.isEmpty(tel)) {
            editTel.setError(getString(R.string.champ_obligatoire));
            return;
        }

        if (contactId == -1) {
            db.insert(new Contact(0, nom, prenom, tel));
            Toast.makeText(this, R.string.contact_ajoute, Toast.LENGTH_SHORT).show();
        } else {
            db.update(new Contact(contactId, nom, prenom, tel));
            Toast.makeText(this, R.string.contact_modifie, Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.supprimer)
                .setMessage(R.string.confirm_suppression_simple)
                .setPositiveButton(R.string.supprimer, (d, w) -> {
                    db.delete(contactId);
                    Toast.makeText(this, R.string.contact_supprime, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(R.string.annuler, null)
                .show();
    }
}
