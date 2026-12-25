package com.ftf.artagi.view;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import com.ftf.artagi.util.WindowInsetsHelper;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.ftf.artagi.R;
import com.ftf.artagi.dao.SquadDbHelper;
import com.ftf.artagi.model.Player;

import java.util.ArrayList;
import java.util.List;

public class SquadManagementActivity extends Activity {

    private Spinner formationSpinner;
    private SquadPitchView pitch;

    private Button btnCreateSquad;
    private Button btnAddPlayer;
    private Button btnSaveSquad;

    private SquadDbHelper database;

    private final String[] formations = {
            "4-3-3",
            "4-4-2",
            "4-2-3-1",
            "3-5-2",
            "3-4-3",
            "5-3-2"
    };

    private boolean squadCreated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_squad_management);
        WindowInsetsHelper.apply(this);
        database = new SquadDbHelper(this);

        formationSpinner = findViewById(R.id.spFormation);

        pitch = findViewById(R.id.squadPitch);

        btnCreateSquad = findViewById(R.id.btnCreateSquad);

        btnAddPlayer = findViewById(R.id.btnAddPlayer);

        btnSaveSquad = findViewById(R.id.btnSaveSquad);

        // FORMATION SELECTOR

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        formations
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        formationSpinner.setAdapter(adapter);

        // GENERATE TACTICAL PLAN

        btnCreateSquad.setOnClickListener(v -> {

            String selectedFormation =
                    formationSpinner.getSelectedItem().toString();

            pitch.setFormation(selectedFormation);

            squadCreated = true;

            Toast.makeText(
                    this,
                    "Formation " + selectedFormation + " generated",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // PLAYER POSITION SELECTION

        pitch.setOnSlotClickListener(
                this::showPlayerSelectionDialog
        );

        // ADD PLAYER

        btnAddPlayer.setOnClickListener(v -> {

            showAddPlayerDialog(null);
        });

        // SAVE SQUAD

        btnSaveSquad.setOnClickListener(v -> {

            saveSquad();
        });
    }

    // SELECT PLAYER FOR POSITION

    private void showPlayerSelectionDialog(int slot) {

        if (!squadCreated) {

            Toast.makeText(
                    this,
                    "Choose a formation first",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        List<Player> allPlayers = database.getAllPlayers();

        List<Player> availablePlayers = new ArrayList<>();

        for (Player player : allPlayers) {

            boolean alreadySelected = false;

            for (int i = 0; i < pitch.getSlotCount(); i++) {

                Player assigned = pitch.getPlayer(i);

                if (assigned != null
                        && assigned.getId() == player.getId()
                        && i != slot) {

                    alreadySelected = true;
                    break;
                }
            }

            if (!alreadySelected) {
                availablePlayers.add(player);
            }
        }

        List<String> labels = new ArrayList<>();

        for (Player player : availablePlayers) {

            labels.add(
                    player.getShirtNumber()
                            + " - "
                            + player.getName()
                            + " ("
                            + player.getPosition()
                            + ")"
            );
        }

        labels.add("+ ADD NEW PLAYER");

        String[] items = labels.toArray(new String[0]);

        new AlertDialog.Builder(this)

                .setTitle(
                        "SELECT PLAYER — " + pitch.getRole(slot)
                )

                .setItems(items, (dialog, which) -> {

                    if (which == availablePlayers.size()) {

                        showAddPlayerDialog(slot);

                    } else {

                        Player selected =
                                availablePlayers.get(which);

                        pitch.assignPlayer(slot, selected);
                    }
                })

                .setNegativeButton("CANCEL", null)

                .show();
    }

    // ADD PLAYER DIALOG

    private void showAddPlayerDialog(Integer targetSlot) {

        LinearLayout layout = new LinearLayout(this);

        layout.setOrientation(LinearLayout.VERTICAL);

        int padding = 40;

        layout.setPadding(
                padding,
                12,
                padding,
                8
        );

        EditText nameInput = new EditText(this);

        nameInput.setHint("Full player name");

        layout.addView(nameInput);

        EditText numberInput = new EditText(this);

        numberInput.setHint("Shirt number (1-99)");

        numberInput.setInputType(2);

        layout.addView(numberInput);

        Spinner positionSpinner = new Spinner(this);

        String[] positions = {
                "Goalkeeper",
                "Defender",
                "Midfielder",
                "Forward"
        };

        ArrayAdapter<String> positionAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        positions
                );

        positionAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        positionSpinner.setAdapter(positionAdapter);

        layout.addView(positionSpinner);

        new AlertDialog.Builder(this)

                .setTitle("ADD NEW PLAYER")

                .setView(layout)

                .setNegativeButton("CANCEL", null)

                .setPositiveButton("SAVE PLAYER", (dialog, which) -> {

                    String name =
                            nameInput.getText().toString().trim();

                    String numberText =
                            numberInput.getText().toString().trim();

                    if (name.isEmpty() || numberText.isEmpty()) {

                        Toast.makeText(
                                this,
                                "Complete all required fields",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    int number;

                    try {

                        number = Integer.parseInt(numberText);

                    } catch (NumberFormatException e) {

                        Toast.makeText(
                                this,
                                "Invalid shirt number",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    if (number < 1 || number > 99) {

                        Toast.makeText(
                                this,
                                "Shirt number must be between 1 and 99",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    // CHECK DUPLICATE SHIRT NUMBER

                    for (Player p : database.getAllPlayers()) {

                        if (p.getShirtNumber() == number) {

                            Toast.makeText(
                                    this,
                                    "This shirt number already exists",
                                    Toast.LENGTH_SHORT
                            ).show();

                            return;
                        }
                    }

                    String position =
                            positionSpinner.getSelectedItem().toString();

                    long playerId = database.addPlayer(
                            name,
                            position,
                            number,
                            null
                    );

                    if (playerId > 0) {

                        Toast.makeText(
                                this,
                                "Player added successfully",
                                Toast.LENGTH_SHORT
                        ).show();

                        // AUTOMATICALLY ASSIGN NEW PLAYER

                        if (targetSlot != null && squadCreated) {

                            Player newPlayer = new Player(
                                    playerId,
                                    name,
                                    position,
                                    number,
                                    null
                            );

                            pitch.assignPlayer(
                                    targetSlot,
                                    newPlayer
                            );
                        }

                    } else {

                        Toast.makeText(
                                this,
                                "Unable to add player",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })

                .show();
    }

    // SAVE TACTICAL SQUAD

    private void saveSquad() {

        if (!squadCreated) {

            Toast.makeText(
                    this,
                    "Generate a formation first",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        int count = pitch.getSlotCount();

        long[] playerIds = new long[count];

        String[] roles = new String[count];

        for (int i = 0; i < count; i++) {

            Player player = pitch.getPlayer(i);

            playerIds[i] = player == null
                    ? -1
                    : player.getId();

            roles[i] = pitch.getRole(i);
        }

        long squadId = database.saveSquad(
                pitch.getFormation(),
                playerIds,
                roles
        );

        if (squadId > 0) {

            Toast.makeText(
                    this,
                    "National squad saved successfully",
                    Toast.LENGTH_LONG
            ).show();

        } else {

            Toast.makeText(
                    this,
                    "Unable to save squad",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (database != null) {
            database.close();
        }
    }
}