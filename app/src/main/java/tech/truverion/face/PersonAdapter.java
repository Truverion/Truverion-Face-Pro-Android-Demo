package tech.truverion.face;

import android.content.Context;
import android.content.DialogInterface;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.text.InputFilter;
import android.text.InputType;
import android.widget.FrameLayout;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;

public class PersonAdapter extends ArrayAdapter<Person> {

    DBManager dbManager;
    public PersonAdapter(Context context, ArrayList<Person> personList) {
        super(context, 0, personList);

        dbManager = new DBManager(context);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        Person person = getItem(position);
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_person, parent, false);
        }

        TextView tvName = (TextView) convertView.findViewById(R.id.textName);
        ImageView faceView = (ImageView) convertView.findViewById(R.id.imageFace);
        Context context = convertView.getContext();

        convertView.findViewById(R.id.buttonDelete).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setTitle("Remove registered face?");
                builder.setMessage("Remove the saved photo and face template for " + person.name + "?");
                builder.setPositiveButton("Remove", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        try {
                            dbManager.deletePerson(person.name);
                            notifyDataSetChanged();
                        } catch (android.database.SQLException error) {
                            Log.e("FaceProfiles", "Could not remove registered face", error);
                            Toast.makeText(context, "Could not remove registered face.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
                builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // Dismiss the dialog if "No" is clicked
                        dialog.dismiss();
                    }
                });
                AlertDialog dialog = builder.create();
                dialog.show();
            }
        });

        convertView.findViewById(R.id.buttonEdit).setOnClickListener(view ->
                showRenameDialog(context, person));
        tvName.setText(person.name);
        faceView.setImageBitmap(person.face);
        // Return the completed view to render on screen
        return convertView;
    }

    private void showRenameDialog(Context context, Person person) {
        EditText input = new EditText(context);
        input.setHint("Profile name");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setSingleLine(true);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(80)});
        input.setText(person.name);
        input.selectAll();
        int padding = Math.round(24 * context.getResources().getDisplayMetrics().density);
        FrameLayout content = new FrameLayout(context);
        content.setPadding(padding, 0, padding, 0);
        content.addView(input, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle("Rename face")
                .setView(content)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null)
                .create();

        Runnable save = () -> {
            String name = input.getText().toString().trim();
            if (name.isEmpty()) {
                input.setError("Enter a name");
                return;
            }
            if (!name.equals(person.name)) {
                try {
                    if (dbManager.updatePerson(person.name, name) == 0) {
                        input.setError("This name is already in use");
                        return;
                    }
                    notifyDataSetChanged();
                } catch (android.database.SQLException error) {
                    Log.e("FaceProfiles", "Could not rename profile", error);
                    input.setError("Could not save the name. Try again.");
                    return;
                }
            }
            dialog.dismiss();
        };

        input.setOnEditorActionListener((field, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_DONE &&
                    (event == null || event.getKeyCode() != KeyEvent.KEYCODE_ENTER ||
                            event.getAction() != KeyEvent.ACTION_DOWN)) return false;
            save.run();
            return true;
        });
        dialog.setOnShowListener(ignored -> {
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(view -> save.run());
            input.requestFocus();
            if (dialog.getWindow() != null) {
                dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE |
                        WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            }
            input.post(() -> {
                InputMethodManager keyboard = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (keyboard != null && dialog.isShowing()) {
                    keyboard.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
                }
            });
        });
        dialog.show();
    }

}