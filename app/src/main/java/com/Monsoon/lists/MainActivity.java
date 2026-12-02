package com.Monsoon.lists;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import com.Monsoon.lists.ListItems.BaseListItem;
import com.Monsoon.lists.ListItems.ListOfListsWrapper;
import com.Monsoon.lists.Lists.BookSeriesList;
import com.Monsoon.lists.Lists.ListOfLists;
import com.Monsoon.lists.backup.BackupSerializer;
import com.Monsoon.lists.backup.BackupStorage;
import com.Monsoon.lists.data.ListsCodec;
import com.Monsoon.lists.data.ListsRepository;
import com.Monsoon.lists.data.db.UnreadableListEntity;
import com.Monsoon.lists.enums.MenuState;
import com.Monsoon.lists.listeners.MainActivityCallback;
import com.Monsoon.lists.listeners.OnMenuItemPressed;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import com.Monsoon.lists.databinding.ActivityMainBinding;
import com.Monsoon.lists.util.Constants;
import com.Monsoon.lists.util.Popup.Popups;

import android.os.CombinedVibration;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.Menu;
import android.view.MenuItem;
import android.util.Log;
import android.widget.Toast;
import android.window.OnBackInvokedDispatcher;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.util.Objects;

//TODO: make dimentions based on screen size
//TODO: make Themes and implement them

public class MainActivity extends AppCompatActivity implements MainActivityCallback {

    private AppBarConfiguration appBarConfiguration;
private ActivityMainBinding binding;
private ListOfLists lists;

private Settings settings;

private MenuState menuState;

private OnMenuItemPressed menuListener;

private Popups popups;

private ListsRepository repository;

private static final String TAG = "MainActivity";

private final ActivityResultLauncher<String> exportBackupLauncher =
        registerForActivityResult(new ActivityResultContracts.CreateDocument("application/json"), this::onExportTargetChosen);

private final ActivityResultLauncher<String[]> restoreBackupLauncher =
        registerForActivityResult(new ActivityResultContracts.OpenDocument(), this::onRestoreFileChosen);


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences prefs = getSharedPreferences(Constants.SHARED_PREFRENCES, Context.MODE_PRIVATE);
        repository = new ListsRepository(this);

        // Shown once the UI is up when something couldn't be loaded.
        String problemMessage = null;

        if (repository.hasData()) {
            ListsCodec.Loaded loaded = repository.load();
            settings = loaded.settings;
            lists = loaded.lists;
            if (!loaded.unreadable.isEmpty()) {
                StringBuilder names = new StringBuilder();
                for (UnreadableListEntity bad : loaded.unreadable) {
                    names.append(getString(R.string.unreadable_list_bullet,
                            bad.name.isEmpty() ? getString(R.string.no_name) : bad.name));
                }
                problemMessage = getString(R.string.load_problem_unreadable_lists,
                        loaded.unreadable.size(), names.toString());
            } else if (loaded.settingsReset) {
                problemMessage = getString(R.string.load_problem_settings_reset);
            }
        } else if (!prefs.getBoolean(Constants.FIRST_OPEN, true)) {
            // First run with the database: bring the data over from the old Lists.dat/Settings.dat.
            // The old files are left in place as a fallback and are no longer written.
            settings = (Settings) TryLoadData(Constants.SETTINGS_FILE_NAME);
            lists = (ListOfLists) TryLoadData(Constants.LIST_FILE_NAME);
            if (settings == null) {
                SetAsideUnreadableFile(Constants.SETTINGS_FILE_NAME);
                settings = new Settings();
            }
            if (lists == null) {
                // Keep the unreadable file aside, start empty instead of crashing, offer a restore.
                SetAsideUnreadableFile(Constants.LIST_FILE_NAME);
                lists = ListOfLists.getListFirstOnFirstLoad(settings);
                problemMessage = getString(R.string.load_problem_lists_unreadable);
            } else {
                lists.relinkAfterRestore(settings);
            }
            repository.saveNow(lists, settings);
        } else {
            settings = new Settings();
            lists = ListOfLists.getListFirstOnFirstLoad(settings);
            repository.saveNow(lists, settings);
        }
        prefs.edit().putBoolean(Constants.FIRST_OPEN, false).apply();


        menuState = MenuState.LIST_OF_LISTS_NORMAL;

         binding = ActivityMainBinding.inflate(getLayoutInflater());
         setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        appBarConfiguration = new AppBarConfiguration.Builder(navController.getGraph()).build();
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);

        popups = new Popups(this, getLayoutInflater());

        if (problemMessage != null) ShowLoadProblemDialog(problemMessage);
    }

    @NonNull
    @Override
    public OnBackInvokedDispatcher getOnBackInvokedDispatcher() {
        return super.getOnBackInvokedDispatcher();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);
        boolean oneSelected;

        switch (menuState){
            case LIST_OF_LISTS_NORMAL:
                menu.getItem(Constants.MENU_SETTINGS).setVisible(true);
                menu.getItem(Constants.MENU_ADD).setVisible(true);
                menu.getItem(Constants.MENU_DONE).setVisible(false);
                menu.getItem(Constants.MENU_DELETE).setVisible(false);
                menu.getItem(Constants.MENU_RANDOMIZE).setVisible(false);
                menu.getItem(Constants.MENU_EDIT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_BACK).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_SELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_DESELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_All_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_CALC_NEW_RELEASE_DATE).setVisible(false);
                menu.getItem(Constants.MENU_SHOW_RELEASE_TRACKER).setVisible(false);
                menu.getItem(Constants.MENU_CHANGE_LIST_NAME).setVisible(false);
                menu.getItem(Constants.MENU_INFO).setVisible(true);
                menu.getItem(Constants.MENU_ADD_TO_OTHER_LIST).setVisible(false);
                menu.getItem(Constants.MENU_LOCK).setVisible(false);
                menu.getItem(Constants.MENU_UNLOCK).setVisible(false);
                Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(false);
                break;
            case LIST_OF_LISTS_ADD_LIST:
            case LIST_OF_LISTS_EDIT_LIST:
                menu.getItem(Constants.MENU_SETTINGS).setVisible(false);
                menu.getItem(Constants.MENU_ADD).setVisible(false);
                menu.getItem(Constants.MENU_DONE).setVisible(true);
                menu.getItem(Constants.MENU_DELETE).setVisible(false);
                menu.getItem(Constants.MENU_RANDOMIZE).setVisible(false);
                menu.getItem(Constants.MENU_EDIT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_BACK).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_SELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_DESELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_All_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_CALC_NEW_RELEASE_DATE).setVisible(false);
                menu.getItem(Constants.MENU_SHOW_RELEASE_TRACKER).setVisible(false);
                menu.getItem(Constants.MENU_CHANGE_LIST_NAME).setVisible(false);
                menu.getItem(Constants.MENU_INFO).setVisible(false);
                menu.getItem(Constants.MENU_ADD_TO_OTHER_LIST).setVisible(false);
                menu.getItem(Constants.MENU_LOCK).setVisible(false);
                menu.getItem(Constants.MENU_UNLOCK).setVisible(false);
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                break;
            case LIST_OF_LISTS_SELECT_MODE:
                menu.getItem(Constants.MENU_SETTINGS).setVisible(false);
                menu.getItem(Constants.MENU_ADD).setVisible(false);
                menu.getItem(Constants.MENU_DONE).setVisible(false);
                menu.getItem(Constants.MENU_DELETE).setVisible(true);
                menu.getItem(Constants.MENU_RANDOMIZE).setVisible(false);
                menu.getItem(Constants.MENU_EDIT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_BACK).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_SELECT_ALL).setVisible(true);
                menu.getItem(Constants.MENU_DESELECT_ALL).setVisible(true);
                menu.getItem(Constants.MENU_RANDOM_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_All_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_CALC_NEW_RELEASE_DATE).setVisible(false);
                menu.getItem(Constants.MENU_SHOW_RELEASE_TRACKER).setVisible(false);
                menu.getItem(Constants.MENU_CHANGE_LIST_NAME).setVisible(false);
                menu.getItem(Constants.MENU_INFO).setVisible(false);
                menu.getItem(Constants.MENU_ADD_TO_OTHER_LIST).setVisible(false);
                menu.getItem(Constants.MENU_LOCK).setVisible(false);
                menu.getItem(Constants.MENU_UNLOCK).setVisible(false);
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                break;
            case NUMBERED_LIST_NORMAL:
                menu.getItem(Constants.MENU_SETTINGS).setVisible(true);
                menu.getItem(Constants.MENU_ADD).setVisible(true);
                menu.getItem(Constants.MENU_DONE).setVisible(false);
                menu.getItem(Constants.MENU_DELETE).setVisible(false);
                menu.getItem(Constants.MENU_RANDOMIZE).setVisible(true);
                menu.getItem(Constants.MENU_EDIT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_BACK).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TO_FRONT).setVisible(true);
                menu.getItem(Constants.MENU_SELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_DESELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_All_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_CALC_NEW_RELEASE_DATE).setVisible(false);
                menu.getItem(Constants.MENU_SHOW_RELEASE_TRACKER).setVisible(false);
                menu.getItem(Constants.MENU_CHANGE_LIST_NAME).setVisible(true);
                menu.getItem(Constants.MENU_ADD_TO_OTHER_LIST).setVisible(false);
                menu.getItem(Constants.MENU_LOCK).setVisible(false);
                menu.getItem(Constants.MENU_UNLOCK).setVisible(false);
                menu.getItem(Constants.MENU_INFO).setVisible(true);
                break;
            case EXPENSE_LIST_ADD:
            case EXPENSE_LIST_EDIT:
            case NUMBERED_LIST_ADD_ITEM:
            case NUMBERED_LIST_EDIT_ITEM:
            case BOOK_LIST_ADD:
            case BOOK_LIST_EDIT:
            case BOOK_SERIES_LIST_ADD:
            case BOOK_SERIES_LIST_EDIT:
            case BOOK_SERIES_ADD:
            case BOOK_SERIES_EDIT:
                menu.getItem(Constants.MENU_SETTINGS).setVisible(false);
                menu.getItem(Constants.MENU_ADD).setVisible(false);
                menu.getItem(Constants.MENU_DONE).setVisible(true);
                menu.getItem(Constants.MENU_DELETE).setVisible(false);
                menu.getItem(Constants.MENU_RANDOMIZE).setVisible(false);
                menu.getItem(Constants.MENU_EDIT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_BACK).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_SELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_DESELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_All_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_CALC_NEW_RELEASE_DATE).setVisible(false);
                menu.getItem(Constants.MENU_SHOW_RELEASE_TRACKER).setVisible(false);
                menu.getItem(Constants.MENU_CHANGE_LIST_NAME).setVisible(false);
                menu.getItem(Constants.MENU_ADD_TO_OTHER_LIST).setVisible(false);
                menu.getItem(Constants.MENU_INFO).setVisible(false);
                menu.getItem(Constants.MENU_LOCK).setVisible(false);
                menu.getItem(Constants.MENU_UNLOCK).setVisible(false);
                break;
            case NUMBERED_LIST_SELECT_MODE:
                oneSelected = lists.getCurrentList().getNumSelected() == 1;
                menu.getItem(Constants.MENU_SETTINGS).setVisible(false);
                menu.getItem(Constants.MENU_ADD).setVisible(false);
                menu.getItem(Constants.MENU_DONE).setVisible(false);
                menu.getItem(Constants.MENU_DELETE).setVisible(true);
                menu.getItem(Constants.MENU_RANDOMIZE).setVisible(false);
                menu.getItem(Constants.MENU_EDIT).setVisible(oneSelected);
                menu.getItem(Constants.MENU_MOVE_TO_FRONT).setVisible(oneSelected);
                menu.getItem(Constants.MENU_MOVE_TO_BACK).setVisible(oneSelected);
                menu.getItem(Constants.MENU_RANDOM_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_SELECT_ALL).setVisible(true);
                menu.getItem(Constants.MENU_DESELECT_ALL).setVisible(true);
                menu.getItem(Constants.MENU_RANDOM_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_All_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_CALC_NEW_RELEASE_DATE).setVisible(false);
                menu.getItem(Constants.MENU_SHOW_RELEASE_TRACKER).setVisible(false);
                menu.getItem(Constants.MENU_CHANGE_LIST_NAME).setVisible(false);
                menu.getItem(Constants.MENU_ADD_TO_OTHER_LIST).setVisible(false);
                menu.getItem(Constants.MENU_INFO).setVisible(false);
                menu.getItem(Constants.MENU_LOCK).setVisible(true);
                menu.getItem(Constants.MENU_UNLOCK).setVisible(true);
                break;
            case BOOK_LIST_NORMAL:
                menu.getItem(Constants.MENU_SETTINGS).setVisible(true);
                menu.getItem(Constants.MENU_ADD).setVisible(true);
                menu.getItem(Constants.MENU_DONE).setVisible(false);
                menu.getItem(Constants.MENU_DELETE).setVisible(false);
                menu.getItem(Constants.MENU_RANDOMIZE).setVisible(true);
                menu.getItem(Constants.MENU_EDIT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_BACK).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TO_FRONT).setVisible(true);
                menu.getItem(Constants.MENU_SELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_DESELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TAG_TO_FRONT).setVisible(true);
                menu.getItem(Constants.MENU_All_TAG_TO_FRONT).setVisible(true);
                menu.getItem(Constants.MENU_CALC_NEW_RELEASE_DATE).setVisible(false);
                menu.getItem(Constants.MENU_SHOW_RELEASE_TRACKER).setVisible(false);
                menu.getItem(Constants.MENU_CHANGE_LIST_NAME).setVisible(true);
                menu.getItem(Constants.MENU_ADD_TO_OTHER_LIST).setVisible(false);
                menu.getItem(Constants.MENU_INFO).setVisible(true);
                menu.getItem(Constants.MENU_LOCK).setVisible(false);
                menu.getItem(Constants.MENU_UNLOCK).setVisible(false);
                break;
            case BOOK_LIST_SELECT_MODE:
                oneSelected = lists.getCurrentList().getNumSelected() == 1;
                menu.getItem(Constants.MENU_SETTINGS).setVisible(false);
                menu.getItem(Constants.MENU_ADD).setVisible(false);
                menu.getItem(Constants.MENU_DONE).setVisible(false);
                menu.getItem(Constants.MENU_DELETE).setVisible(true);
                menu.getItem(Constants.MENU_RANDOMIZE).setVisible(false);
                menu.getItem(Constants.MENU_EDIT).setVisible(oneSelected);
                menu.getItem(Constants.MENU_MOVE_TO_FRONT).setVisible(oneSelected);
                menu.getItem(Constants.MENU_MOVE_TO_BACK).setVisible(oneSelected);
                menu.getItem(Constants.MENU_RANDOM_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_SELECT_ALL).setVisible(true);
                menu.getItem(Constants.MENU_DESELECT_ALL).setVisible(true);
                menu.getItem(Constants.MENU_RANDOM_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_All_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_CALC_NEW_RELEASE_DATE).setVisible(false);
                menu.getItem(Constants.MENU_SHOW_RELEASE_TRACKER).setVisible(false);
                menu.getItem(Constants.MENU_CHANGE_LIST_NAME).setVisible(false);
                menu.getItem(Constants.MENU_ADD_TO_OTHER_LIST).setVisible(oneSelected);
                menu.getItem(Constants.MENU_INFO).setVisible(false);
                menu.getItem(Constants.MENU_LOCK).setVisible(true);
                menu.getItem(Constants.MENU_UNLOCK).setVisible(true);
                break;
            case BOOK_SERIES_LIST_NORMAL:
                menu.getItem(Constants.MENU_SETTINGS).setVisible(true);
                menu.getItem(Constants.MENU_ADD).setVisible(true);
                menu.getItem(Constants.MENU_DONE).setVisible(false);
                menu.getItem(Constants.MENU_DELETE).setVisible(false);
                menu.getItem(Constants.MENU_RANDOMIZE).setVisible(false);
                menu.getItem(Constants.MENU_EDIT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_BACK).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_SELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_DESELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_All_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_CALC_NEW_RELEASE_DATE).setVisible(false);
                menu.getItem(Constants.MENU_SHOW_RELEASE_TRACKER).setVisible(true);
                menu.getItem(Constants.MENU_CHANGE_LIST_NAME).setVisible(true);
                menu.getItem(Constants.MENU_CHANGE_LIST_NAME).setTitle(R.string.menu_change_list_name);
                menu.getItem(Constants.MENU_ADD_TO_OTHER_LIST).setVisible(false);
                menu.getItem(Constants.MENU_INFO).setVisible(true);
                menu.getItem(Constants.MENU_LOCK).setVisible(false);
                menu.getItem(Constants.MENU_UNLOCK).setVisible(false);
                break;
            case BOOK_SERIES_LIST_SELECT_MODE:
                oneSelected = lists.getCurrentList().getNumSelected() == 1;
                menu.getItem(Constants.MENU_SETTINGS).setVisible(false);
                menu.getItem(Constants.MENU_ADD).setVisible(false);
                menu.getItem(Constants.MENU_DONE).setVisible(false);
                menu.getItem(Constants.MENU_DELETE).setVisible(true);
                menu.getItem(Constants.MENU_RANDOMIZE).setVisible(false);
                menu.getItem(Constants.MENU_EDIT).setVisible(oneSelected);
                menu.getItem(Constants.MENU_MOVE_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_BACK).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_SELECT_ALL).setVisible(true);
                menu.getItem(Constants.MENU_DESELECT_ALL).setVisible(true);
                menu.getItem(Constants.MENU_RANDOM_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_All_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_CALC_NEW_RELEASE_DATE).setVisible(false);
                menu.getItem(Constants.MENU_SHOW_RELEASE_TRACKER).setVisible(false);
                menu.getItem(Constants.MENU_CHANGE_LIST_NAME).setVisible(oneSelected);
                menu.getItem(Constants.MENU_CHANGE_LIST_NAME).setTitle(R.string.menu_change_book_series_name);
                menu.getItem(Constants.MENU_ADD_TO_OTHER_LIST).setVisible(oneSelected);
                menu.getItem(Constants.MENU_INFO).setVisible(false);
                menu.getItem(Constants.MENU_LOCK).setVisible(false);
                menu.getItem(Constants.MENU_UNLOCK).setVisible(false);
                break;
            case BOOK_SERIES_NORMAL:
                menu.getItem(Constants.MENU_SETTINGS).setVisible(false);
                menu.getItem(Constants.MENU_ADD).setVisible(true);
                menu.getItem(Constants.MENU_DONE).setVisible(false);
                menu.getItem(Constants.MENU_DELETE).setVisible(false);
                menu.getItem(Constants.MENU_RANDOMIZE).setVisible(false);
                menu.getItem(Constants.MENU_EDIT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_BACK).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_SELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_DESELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_All_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_CALC_NEW_RELEASE_DATE).setVisible(true);
                menu.getItem(Constants.MENU_SHOW_RELEASE_TRACKER).setVisible(false);
                menu.getItem(Constants.MENU_CHANGE_LIST_NAME).setVisible(true);
                menu.getItem(Constants.MENU_CHANGE_LIST_NAME).setTitle(R.string.menu_change_book_series_name);
                menu.getItem(Constants.MENU_ADD_TO_OTHER_LIST).setVisible(false);
                menu.getItem(Constants.MENU_INFO).setVisible(true);
                menu.getItem(Constants.MENU_LOCK).setVisible(false);
                menu.getItem(Constants.MENU_UNLOCK).setVisible(false);
                break;
            case BOOK_SERIES_SELECT_MODE:
                oneSelected = ((BookSeriesList)lists.getCurrentList()).getCurrentItem().getNumSelected() == 1;
                menu.getItem(Constants.MENU_SETTINGS).setVisible(false);
                menu.getItem(Constants.MENU_ADD).setVisible(false);
                menu.getItem(Constants.MENU_DONE).setVisible(false);
                menu.getItem(Constants.MENU_DELETE).setVisible(true);
                menu.getItem(Constants.MENU_RANDOMIZE).setVisible(false);
                menu.getItem(Constants.MENU_EDIT).setVisible(oneSelected);
                menu.getItem(Constants.MENU_MOVE_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_BACK).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_SELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_DESELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_All_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_CALC_NEW_RELEASE_DATE).setVisible(false);
                menu.getItem(Constants.MENU_SHOW_RELEASE_TRACKER).setVisible(false);
                menu.getItem(Constants.MENU_CHANGE_LIST_NAME).setVisible(oneSelected);
                menu.getItem(Constants.MENU_CHANGE_LIST_NAME).setTitle(R.string.menu_change_book_name);
                menu.getItem(Constants.MENU_ADD_TO_OTHER_LIST).setVisible(oneSelected);
                menu.getItem(Constants.MENU_INFO).setVisible(false);
                menu.getItem(Constants.MENU_LOCK).setVisible(false);
                menu.getItem(Constants.MENU_UNLOCK).setVisible(false);
                break;
            case EXPENSE_MAIN:
                menu.getItem(Constants.MENU_SETTINGS).setVisible(true);
                menu.getItem(Constants.MENU_ADD).setVisible(false);
                menu.getItem(Constants.MENU_DONE).setVisible(false);
                menu.getItem(Constants.MENU_DELETE).setVisible(false);
                menu.getItem(Constants.MENU_RANDOMIZE).setVisible(false);
                menu.getItem(Constants.MENU_EDIT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_BACK).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_SELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_DESELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_All_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_CALC_NEW_RELEASE_DATE).setVisible(false);
                menu.getItem(Constants.MENU_SHOW_RELEASE_TRACKER).setVisible(false);
                menu.getItem(Constants.MENU_CHANGE_LIST_NAME).setVisible(false);
                menu.getItem(Constants.MENU_ADD_TO_OTHER_LIST).setVisible(false);
                menu.getItem(Constants.MENU_INFO).setVisible(true);
                menu.getItem(Constants.MENU_LOCK).setVisible(false);
                menu.getItem(Constants.MENU_UNLOCK).setVisible(false);
                break;
            case EXPENSE_LIST_NORMAL:
                menu.getItem(Constants.MENU_SETTINGS).setVisible(true);
                menu.getItem(Constants.MENU_ADD).setVisible(true);
                menu.getItem(Constants.MENU_DONE).setVisible(false);
                menu.getItem(Constants.MENU_DELETE).setVisible(false);
                menu.getItem(Constants.MENU_RANDOMIZE).setVisible(false);
                menu.getItem(Constants.MENU_EDIT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_BACK).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_SELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_DESELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_All_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_CALC_NEW_RELEASE_DATE).setVisible(false);
                menu.getItem(Constants.MENU_SHOW_RELEASE_TRACKER).setVisible(false);
                menu.getItem(Constants.MENU_CHANGE_LIST_NAME).setVisible(true);
                menu.getItem(Constants.MENU_ADD_TO_OTHER_LIST).setVisible(false);
                menu.getItem(Constants.MENU_INFO).setVisible(true);
                menu.getItem(Constants.MENU_LOCK).setVisible(false);
                menu.getItem(Constants.MENU_UNLOCK).setVisible(false);
                break;
            case EXPENSE_LIST_SELECT_MODE:
                oneSelected = lists.getCurrentList().getNumSelected() == 1;
                menu.getItem(Constants.MENU_SETTINGS).setVisible(false);
                menu.getItem(Constants.MENU_ADD).setVisible(false);
                menu.getItem(Constants.MENU_DONE).setVisible(false);
                menu.getItem(Constants.MENU_DELETE).setVisible(true);
                menu.getItem(Constants.MENU_RANDOMIZE).setVisible(false);
                menu.getItem(Constants.MENU_EDIT).setVisible(oneSelected);
                menu.getItem(Constants.MENU_MOVE_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_BACK).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_SELECT_ALL).setVisible(true);
                menu.getItem(Constants.MENU_DESELECT_ALL).setVisible(true);
                menu.getItem(Constants.MENU_RANDOM_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_All_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_CALC_NEW_RELEASE_DATE).setVisible(false);
                menu.getItem(Constants.MENU_SHOW_RELEASE_TRACKER).setVisible(false);
                menu.getItem(Constants.MENU_CHANGE_LIST_NAME).setVisible(false);
                menu.getItem(Constants.MENU_ADD_TO_OTHER_LIST).setVisible(false);
                menu.getItem(Constants.MENU_INFO).setVisible(false);
                menu.getItem(Constants.MENU_LOCK).setVisible(false);
                menu.getItem(Constants.MENU_UNLOCK).setVisible(false);
                break;
            case BUDGET_NORMAL:
                menu.getItem(Constants.MENU_SETTINGS).setVisible(true);
                menu.getItem(Constants.MENU_ADD).setVisible(false);
                menu.getItem(Constants.MENU_DONE).setVisible(false);
                menu.getItem(Constants.MENU_DELETE).setVisible(false);
                menu.getItem(Constants.MENU_RANDOMIZE).setVisible(false);
                menu.getItem(Constants.MENU_EDIT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_BACK).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_SELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_DESELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_All_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_CALC_NEW_RELEASE_DATE).setVisible(false);
                menu.getItem(Constants.MENU_SHOW_RELEASE_TRACKER).setVisible(false);
                menu.getItem(Constants.MENU_CHANGE_LIST_NAME).setVisible(false);
                menu.getItem(Constants.MENU_ADD_TO_OTHER_LIST).setVisible(false);
                menu.getItem(Constants.MENU_INFO).setVisible(true);
                menu.getItem(Constants.MENU_LOCK).setVisible(false);
                menu.getItem(Constants.MENU_UNLOCK).setVisible(false);
            default:
                menu.getItem(Constants.MENU_SETTINGS).setVisible(true);
                menu.getItem(Constants.MENU_ADD).setVisible(true);
                menu.getItem(Constants.MENU_DONE).setVisible(false);
                menu.getItem(Constants.MENU_DELETE).setVisible(false);
                menu.getItem(Constants.MENU_RANDOMIZE).setVisible(false);
                menu.getItem(Constants.MENU_EDIT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_MOVE_TO_BACK).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_SELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_DESELECT_ALL).setVisible(false);
                menu.getItem(Constants.MENU_RANDOM_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_All_TAG_TO_FRONT).setVisible(false);
                menu.getItem(Constants.MENU_CALC_NEW_RELEASE_DATE).setVisible(false);
                menu.getItem(Constants.MENU_SHOW_RELEASE_TRACKER).setVisible(false);
                menu.getItem(Constants.MENU_CHANGE_LIST_NAME).setVisible(false);
                menu.getItem(Constants.MENU_ADD_TO_OTHER_LIST).setVisible(false);
                menu.getItem(Constants.MENU_INFO).setVisible(false);
                menu.getItem(Constants.MENU_LOCK).setVisible(false);
                menu.getItem(Constants.MENU_UNLOCK).setVisible(false);

        }
        boolean showBackupItems = menuState == MenuState.LIST_OF_LISTS_NORMAL;
        menu.getItem(Constants.MENU_EXPORT_BACKUP).setVisible(showBackupItems);
        menu.getItem(Constants.MENU_RESTORE_BACKUP).setVisible(showBackupItems);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        int currentId = navController.getCurrentDestination().getId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_settings) {
            return true;
        }

        if (id == R.id.action_add){
            menuListener.OnAddPressed();
        }

        if (id == R.id.action_done){
            menuListener.OnDonePressed();
        }

        if (id == R.id.action_delete) {
            menuListener.OnDeletePressed();
        }
        if (id == R.id.action_randomize_list){
            menuListener.OnRandomizePressed();
        }
        if (id == R.id.action_edit){
            menuListener.OnEditPressed();
        }
        if (id == R.id.action_move_to_front){
            menuListener.OnMoveToFrontPressed();
        }
        if (id == R.id.action_move_to_back){
            menuListener.OnMoveToBackPressed();
        }
        if (id == R.id.action_random_to_front){
            menuListener.OnRandomToFront();
        }
        if (id == R.id.action_select_all){
            menuListener.OnSelectAll(true);
        }
        if (id == R.id.action_deselect_all){
            menuListener.OnSelectAll(false);
        }

        if (id == R.id.action_random_tag_to_front){
            menuListener.OnRandomTagToFront();
        }

        if (id == R.id.action_all_tag_to_front){
            menuListener.OnAllTagToFront();
        }
        if (id == R.id.action_calc_new_release_date){
            menuListener.EstimateReleaseDate();
        }

        if (id == R.id.action_show_release_tracker){
            menuListener.LoadBookReleaseTracker();
        }

        if (id == R.id.action_change_list_name){
            menuListener.OnChangeTitle();
        }

        if (id == R.id.action_add_to_other_list){
            menuListener.OnAddToOtherPressed();
        }

        if (id == R.id.action_lock){
            menuListener.OnLockChange(true);
        }

        if (id == R.id.action_unlock){
            menuListener.OnLockChange(false);
        }

        if (id == R.id.action_info){
            //Todo
        }

        if (id == R.id.action_export_backup){
            exportBackupLauncher.launch(BackupStorage.suggestedExportName());
            return true;
        }

        if (id == R.id.action_restore_backup){
            restoreBackupLauncher.launch(new String[]{"application/json", "application/octet-stream", "text/plain"});
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        menuListener.OnBackPressed();
        return false;
    }

    @Override
    public Settings getSettings(){
        return settings;
    }

    @Override
    public ListOfLists getUserLists(){
        return lists;
    }

    @Override
    public MenuState getMenuState() {
        return this.menuState;
    }

    @Override
    public Popups getPopupGenerator() {
        return popups;
    }


    @Override
    public void OnListChange(){
        lists.moveCurrentListToFront();
        repository.saveAsync(lists, settings);
    }

    @Override
    public void OnSettingsChanged(){
        repository.saveAsync(lists, settings);
    }

    @Override
    public void onMenuContextChanged(MenuState menuState){
        this.menuState = menuState;

        invalidateMenu();
    }

    @Override
    public void changeToolbarTitle(@NonNull String title){
        try{
            getSupportActionBar().setTitle(title);
        } catch (NullPointerException ignored){}
    }

    @Override
    public void setMenuListener(OnMenuItemPressed listener){
        menuListener = listener;
    }

    @Override
    public void assignIds(){
        for (int i = 0; i < lists.getList().size(); i++){
            BaseListItem item = lists.getList().get(i);
            if (item instanceof ListOfListsWrapper){
                ((ListOfListsWrapper) item).getList().setId(i);
            }
        }
    }

    @Override
    public void VibratePhone(long milliseconds) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager vibratorManager = (VibratorManager) getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            if (vibratorManager != null){
                VibrationEffect effect = VibrationEffect.createOneShot(milliseconds, VibrationEffect.DEFAULT_AMPLITUDE);

                CombinedVibration combinedVibration = CombinedVibration.createParallel(effect);
                vibratorManager.vibrate(combinedVibration);
            }
        }
    }

    /** Like LoadData, but returns null instead of crashing when the file can't be read. */
    private Object TryLoadData(String fileName){
        try {
            return LoadData(fileName);
        } catch (RuntimeException e) {
            Log.e(TAG, "Couldn't load " + fileName, e);
            return null;
        }
    }

    /** Renames an unreadable data file so the next save doesn't overwrite it. */
    private void SetAsideUnreadableFile(String fileName){
        File file = new File(getFilesDir(), fileName);
        if (!file.exists()) return;
        File aside = new File(getFilesDir(), fileName + ".unreadable-" + System.currentTimeMillis());
        if (!file.renameTo(aside)) Log.e(TAG, "Couldn't set aside " + fileName);
    }

    //region Backups in shared storage (only when picked from the menu)

    private String BuildBackupJson(){
        int versionCode = 0;
        String versionName = "";
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            versionCode = (int) info.getLongVersionCode();
            versionName = info.versionName;
        } catch (PackageManager.NameNotFoundException ignored) {}
        return BackupSerializer.toJson(lists, settings, versionCode, versionName);
    }

    private void onExportTargetChosen(Uri uri){
        if (uri == null) return;
        try {
            BackupStorage.writeToUri(this, uri, BuildBackupJson());
            Toast.makeText(this, R.string.backup_saved, Toast.LENGTH_SHORT).show();
        } catch (IOException | RuntimeException e) {
            Log.e(TAG, "Export failed", e);
            Toast.makeText(this, R.string.backup_save_failed, Toast.LENGTH_LONG).show();
        }
    }

    private void onRestoreFileChosen(Uri uri){
        if (uri == null) return;
        BackupSerializer.Backup backup;
        try {
            backup = BackupSerializer.fromJson(BackupStorage.readFromUri(this, uri));
        } catch (BackupSerializer.BackupFormatException e) {
            Log.e(TAG, "Restore failed", e);
            new AlertDialog.Builder(this)
                    .setTitle(R.string.backup_cant_restore)
                    .setMessage(BackupErrorMessage(e.reason))
                    .setPositiveButton(R.string.ok, null)
                    .show();
            return;
        } catch (IOException e) {
            Log.e(TAG, "Restore failed", e);
            Toast.makeText(this, R.string.backup_open_failed, Toast.LENGTH_LONG).show();
            return;
        }

        String made = backup.createdAt == null ? getString(R.string.backup_unknown_date) : backup.createdAt.replace('T', ' ').replaceAll("(\\.\\d+)?Z$", " UTC");
        new AlertDialog.Builder(this)
                .setTitle(R.string.backup_restore_title)
                .setMessage(getString(R.string.backup_restore_message,
                        backup.listCount(), made, BackupStorage.FOLDER))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.restore, (d, w) -> ApplyRestore(backup))
                .show();
    }

    private void ApplyRestore(BackupSerializer.Backup backup){
        try {
            BackupStorage.writeBeforeRestoreCopy(this, BuildBackupJson());
        } catch (IOException | RuntimeException e) {
            Log.e(TAG, "Couldn't save a copy before restoring", e);
            new AlertDialog.Builder(this)
                    .setTitle(R.string.backup_restore_stopped)
                    .setMessage(R.string.backup_restore_stopped_message)
                    .setPositiveButton(R.string.ok, null)
                    .show();
            return;
        }
        settings = backup.settings;
        lists = backup.lists;
        repository.saveNow(lists, settings);
        Toast.makeText(this, R.string.backup_restored, Toast.LENGTH_SHORT).show();
        recreate();
    }

    private String BackupErrorMessage(BackupSerializer.BackupFormatException.Reason reason){
        switch (reason){
            case TOO_NEW: return getString(R.string.backup_error_too_new);
            case DAMAGED: return getString(R.string.backup_error_damaged);
            case NO_LISTS: return getString(R.string.backup_error_no_lists);
            default: return getString(R.string.backup_error_not_a_backup);
        }
    }

    private void ShowLoadProblemDialog(String message){
        new AlertDialog.Builder(this)
                .setTitle(R.string.load_problem_title)
                .setMessage(getString(R.string.load_problem_message, message))
                .setNegativeButton(R.string.not_now, null)
                .setPositiveButton(R.string.restore, (d, w) ->
                        restoreBackupLauncher.launch(new String[]{"application/json", "application/octet-stream", "text/plain"}))
                .show();
    }

    //endregion

    private Object LoadData(String fileName){
        Object out;
        try {
            FileInputStream fis = openFileInput(fileName);
            ObjectInputStream ois = new ObjectInputStream(fis);
            out = ois.readObject();
            ois.close();
            fis.close();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        return out;
    }
}