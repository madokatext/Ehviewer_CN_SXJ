/*
 * Copyright (C) 2015 Hippo Seven
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.hippo.ehviewer.widget;

import android.app.DatePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import com.hippo.ehviewer.R;
import com.hippo.ehviewer.Settings;
import com.hippo.ehviewer.client.EhUrl;
import com.hippo.lib.yorozuya.NumberUtils;

import java.util.Calendar;
import java.util.Locale;

public class AdvanceSearchTable extends LinearLayout {

    private static final String STATE_KEY_SUPER = "super";
    private static final String STATE_KEY_ADVANCE_SEARCH = "advance_search";
    private static final String STATE_KEY_MIN_RATING = "min_rating";
    private static final String STATE_KEY_MIN_RATING_COUNT = "min_rating_count";
    private static final String STATE_KEY_LATEST_UPLOAD_DATE = "latest_upload_date";
    private static final String STATE_KEY_PAGE_FROM = "page_from";
    private static final String STATE_KEY_PAGE_TO = "page_to";

    public static final int SNAME = 0x1;
    public static final int STAGS = 0x2;
    public static final int SDESC = 0x4;
    public static final int STORR = 0x8;
    public static final int STO = 0x10;
    public static final int SDT1 = 0x20;
    public static final int SDT2 = 0x40;
    public static final int SH = 0x80;
    public static final int SFL = 0x100;
    public static final int SFU = 0x200;
    public static final int SFT = 0x400;
    // Local flag. Keep bits 11..30 free for the saved minimum rating count.
    public static final int EX_ONLY = Integer.MIN_VALUE;

    private CheckBox mSname;
    private CheckBox mStags;
    private CheckBox mSdesc;
    private CheckBox mStorr;
    private CheckBox mSto;
    private CheckBox mSdt1;
    private CheckBox mSdt2;
    private CheckBox mSh;
    private CheckBox mExOnly;
    private CheckBox mSr;
    private Spinner mMinRating;
    private CheckBox mSrc;
    private EditText mMinRatingCount;
    private CheckBox mLatestUploadDateEnabled;
    private Button mLatestUploadDateButton;
    private int mLatestUploadYear;
    private int mLatestUploadMonth;
    private int mLatestUploadDay;
    private CheckBox mSp;
    private EditText mSpf;
    private EditText mSpt;
    private CheckBox mSfl;
    private CheckBox mSfu;
    private CheckBox mSft;

    public AdvanceSearchTable(Context context) {
        super(context);
        init();
    }

    public AdvanceSearchTable(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public void init() {
        setOrientation(LinearLayout.VERTICAL);

        LayoutInflater inflater = LayoutInflater.from(getContext());
         inflater.inflate(R.layout.widget_advance_search_table, this);

//        ViewGroup row0 = (ViewGroup) getChildAt(0);
//        mSname = (CheckBox) row0.getChildAt(0);
//        mStags = (CheckBox) row0.getChildAt(1);
        mSname = (CheckBox)findViewById(R.id.search_gallery);

        mStags = (CheckBox) findViewById(R.id.search_gallery_tags);

//        ViewGroup row1 = (ViewGroup) getChildAt(1);
//        mSdesc = (CheckBox) row1.getChildAt(0);
//        mStorr = (CheckBox) row1.getChildAt(1);
        mSdesc = (CheckBox) findViewById(R.id.search_gallery_description);

        mStorr = (CheckBox) findViewById(R.id.search_torrent_filenames);

//        ViewGroup row2 = (ViewGroup) getChildAt(2);
//        mSto = (CheckBox) row2.getChildAt(0);
//        mSdt1 = (CheckBox) row2.getChildAt(1);
        mSto = (CheckBox) findViewById(R.id.only_show_galleries_with_torrents);
        mSdt1 = (CheckBox) findViewById(R.id.search_low_power_tags);

//        ViewGroup row3 = (ViewGroup) getChildAt(3);
//        mSdt2 = (CheckBox) row3.getChildAt(0);
//        mSh = (CheckBox) row3.getChildAt(1);
        mSdt2 = (CheckBox) findViewById(R.id.search_downvoted_tags);
        mSh = (CheckBox) findViewById(R.id.search_expunged_galleries);
        mExOnly = findViewById(R.id.search_ex_only);
        updateSite();

//        ViewGroup row4 = (ViewGroup) getChildAt(4);
//        mSr = (CheckBox) row4.getChildAt(0);
//        mMinRating = (Spinner) row4.getChildAt(1);
        mSr = (CheckBox) findViewById(R.id.minimum_rating);
        mMinRating = (Spinner)findViewById(R.id.search_min_rating);

        mSrc = (CheckBox) findViewById(R.id.minimum_rating_count);
        mMinRatingCount = (EditText) findViewById(R.id.search_min_rating_count);

        mLatestUploadDateEnabled = (CheckBox) findViewById(R.id.latest_upload_date);
        mLatestUploadDateButton = (Button) findViewById(R.id.search_latest_upload_date);
        setLatestUploadDateSelection(Calendar.getInstance());
        mLatestUploadDateButton.setOnClickListener(v -> showLatestUploadDatePicker());

//        ViewGroup row5 = (ViewGroup) getChildAt(5);
//        mSp = (CheckBox) row5.getChildAt(0);
//        mSpf = (EditText) row5.getChildAt(1);
//        mSpt = (EditText) row5.getChildAt(3);
        mSp = (CheckBox) findViewById(R.id.pages_setting);
        mSpf = (EditText) findViewById(R.id.spf);
        mSpt = (EditText) findViewById(R.id.spt);

//        ViewGroup row7 = (ViewGroup) getChildAt(7);
//        mSfl = (CheckBox) row7.getChildAt(0);
//        mSfu = (CheckBox) row7.getChildAt(1);
//        mSft = (CheckBox) row7.getChildAt(2);
        mSfl = (CheckBox) findViewById(R.id.disable_default_filter_language);
        mSfu = (CheckBox) findViewById(R.id.disable_default_filter_uploader);
        mSft = (CheckBox) findViewById(R.id.disable_default_filter_tags);

        // Avoid java.lang.IllegalStateException: focus search returned a view that wasn't able to take focus!
        mSpt.setOnEditorActionListener((v, actionId, event) -> {
            View nextView = v.focusSearch(View.FOCUS_DOWN);
            if (nextView != null) {
                nextView.requestFocus(View.FOCUS_DOWN);
            }
            return true;
        });
    }

    public void updateSite() {
        mExOnly.setVisibility(Settings.getGallerySite() == EhUrl.SITE_EX ? VISIBLE : GONE);
    }

    public boolean isExOnly() {
        return Settings.getGallerySite() == EhUrl.SITE_EX && mExOnly.isChecked();
    }

    public void setExOnly(boolean enabled) {
        mExOnly.setChecked(enabled);
    }

    public int getAdvanceSearch() {
        int advanceSearch = 0;
        if (mSname.isChecked()) advanceSearch |= SNAME;
        if (mStags.isChecked()) advanceSearch |= STAGS;
        if (mSdesc.isChecked()) advanceSearch |= SDESC;
        if (mStorr.isChecked()) advanceSearch |= STORR;
        if (mSto.isChecked()) advanceSearch |= STO;
        if (mSdt1.isChecked()) advanceSearch |= SDT1;
        if (mSdt2.isChecked()) advanceSearch |= SDT2;
        if (mSh.isChecked()) advanceSearch |= SH;
        if (mSfl.isChecked()) advanceSearch |= SFL;
        if (mSfu.isChecked()) advanceSearch |= SFU;
        if (mSft.isChecked()) advanceSearch |= SFT;
        if (isExOnly()) advanceSearch |= EX_ONLY;
        return advanceSearch;
    }

    public int getMinRating() {
        int position = mMinRating.getSelectedItemPosition();
        if (mSr.isChecked() && position >= 0) {
            return position + 2;
        } else {
            return -1;
        }
    }

    public int getMinRatingCount() {
        if (mSrc.isChecked()) {
            int value = NumberUtils.parseIntSafely(mMinRatingCount.getText().toString(), -1);
            return value > 0 ? value : -1;
        }
        return -1;
    }

    public int getPageFrom() {
        if (mSp.isChecked()) {
            return NumberUtils.parseIntSafely(mSpf.getText().toString(), -1);
        }
        return -1;
    }

    public String getLatestUploadDate() {
        if (!mLatestUploadDateEnabled.isChecked()) {
            return null;
        }
        return formatLatestUploadDate();
    }

    public int getPageTo() {
        if (mSp.isChecked()) {
            return NumberUtils.parseIntSafely(mSpt.getText().toString(), -1);
        }
        return -1;
    }

    public void setAdvanceSearch(int advanceSearch) {
        mSname.setChecked(NumberUtils.int2boolean(advanceSearch & SNAME));
        mStags.setChecked(NumberUtils.int2boolean(advanceSearch & STAGS));
        mSdesc.setChecked(NumberUtils.int2boolean(advanceSearch & SDESC));
        mStorr.setChecked(NumberUtils.int2boolean(advanceSearch & STORR));
        mSto.setChecked(NumberUtils.int2boolean(advanceSearch & STO));
        mSdt1.setChecked(NumberUtils.int2boolean(advanceSearch & SDT1));
        mSdt2.setChecked(NumberUtils.int2boolean(advanceSearch & SDT2));
        mSh.setChecked(NumberUtils.int2boolean(advanceSearch & SH));
        mSfl.setChecked(NumberUtils.int2boolean(advanceSearch & SFL));
        mSfu.setChecked(NumberUtils.int2boolean(advanceSearch & SFU));
        mSft.setChecked(NumberUtils.int2boolean(advanceSearch & SFT));
        setExOnly(advanceSearch != -1 && (advanceSearch & EX_ONLY) != 0);
    }

    public void setMinRating(int minRating) {
        if (minRating >= 2 && minRating <= 5) {
            mSr.setChecked(true);
            mMinRating.setSelection(minRating - 2);
        } else {
            mSr.setChecked(false);
        }
    }

    public void setMinRatingCount(int minRatingCount) {
        if (minRatingCount > 0) {
            mSrc.setChecked(true);
            mMinRatingCount.setText(Integer.toString(minRatingCount));
        } else {
            mSrc.setChecked(false);
            mMinRatingCount.setText(null);
        }
    }

    public void setLatestUploadDate(String latestUploadDate) {
        if (latestUploadDate == null) {
            mLatestUploadDateEnabled.setChecked(false);
            return;
        }

        String[] parts = latestUploadDate.split("-");
        if (parts.length != 3) {
            mLatestUploadDateEnabled.setChecked(false);
            return;
        }

        int year = NumberUtils.parseIntSafely(parts[0], -1);
        int month = NumberUtils.parseIntSafely(parts[1], -1);
        int day = NumberUtils.parseIntSafely(parts[2], -1);
        Calendar selected = Calendar.getInstance();
        selected.setLenient(false);
        selected.clear();
        selected.set(year, month - 1, day);
        try {
            selected.getTimeInMillis();
        } catch (IllegalArgumentException e) {
            mLatestUploadDateEnabled.setChecked(false);
            return;
        }

        setLatestUploadDateSelection(selected);
        mLatestUploadDateEnabled.setChecked(true);
    }

    private void showLatestUploadDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(
                getContext(),
                (view, year, month, day) -> {
                    mLatestUploadYear = year;
                    mLatestUploadMonth = month + 1;
                    mLatestUploadDay = day;
                    updateLatestUploadDateButton();
                    mLatestUploadDateEnabled.setChecked(true);
                },
                mLatestUploadYear,
                mLatestUploadMonth - 1,
                mLatestUploadDay);

        Calendar minDate = Calendar.getInstance();
        minDate.clear();
        minDate.set(2007, Calendar.MARCH, 20);
        dialog.getDatePicker().setMinDate(minDate.getTimeInMillis());
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    private void setLatestUploadDateSelection(Calendar selected) {
        mLatestUploadYear = selected.get(Calendar.YEAR);
        mLatestUploadMonth = selected.get(Calendar.MONTH) + 1;
        mLatestUploadDay = selected.get(Calendar.DAY_OF_MONTH);
        updateLatestUploadDateButton();
    }

    private void updateLatestUploadDateButton() {
        mLatestUploadDateButton.setText(formatLatestUploadDate());
    }

    private String formatLatestUploadDate() {
        return String.format(Locale.US, "%04d-%02d-%02d",
                mLatestUploadYear, mLatestUploadMonth, mLatestUploadDay);
    }

    public void setPageFrom(int pageFrom) {
        if (pageFrom > 0) {
//            mSpf.setText(Integer.toString(pageFrom));
            String setS = Integer.toString(pageFrom);
            mSpf.setText(setS);
            mSp.setChecked(true);
        } else {
            mSp.setChecked(false);
            mSpf.setText(null);
        }
    }

    public void setPageTo(int pageTo) {
        if (pageTo > 0) {
//            mSpt.setText(Integer.toString(pageTo));
            String setS = Integer.toString(pageTo);
            mSpt.setText(setS);
            mSp.setChecked(true);
        } else {
            mSp.setChecked(false);
            mSpt.setText(null);
        }
    }

    @Override
    public Parcelable onSaveInstanceState() {
        final Bundle state = new Bundle();
        state.putParcelable(STATE_KEY_SUPER, super.onSaveInstanceState());
        state.putInt(STATE_KEY_ADVANCE_SEARCH, getAdvanceSearch());
        state.putInt(STATE_KEY_MIN_RATING, getMinRating());
        state.putInt(STATE_KEY_MIN_RATING_COUNT, getMinRatingCount());
        state.putString(STATE_KEY_LATEST_UPLOAD_DATE, getLatestUploadDate());
        state.putInt(STATE_KEY_PAGE_FROM, getPageFrom());
        state.putInt(STATE_KEY_PAGE_TO, getPageTo());
        return state;
    }

    @Override
    public void onRestoreInstanceState(Parcelable state) {
        if (state instanceof Bundle) {
            final Bundle savedState = (Bundle) state;
            super.onRestoreInstanceState(savedState.getParcelable(STATE_KEY_SUPER));
            setAdvanceSearch(savedState.getInt(STATE_KEY_ADVANCE_SEARCH));
            setMinRating(savedState.getInt(STATE_KEY_MIN_RATING));
            setMinRatingCount(savedState.getInt(STATE_KEY_MIN_RATING_COUNT, -1));
            setLatestUploadDate(savedState.getString(STATE_KEY_LATEST_UPLOAD_DATE));
            setPageFrom(savedState.getInt(STATE_KEY_PAGE_FROM));
            setPageTo(savedState.getInt(STATE_KEY_PAGE_TO));
        }
    }
}
