package ca.umanitoba.comp3350.cashyy.presentation;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.intent.Intents.intending;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasAction;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.*;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Intent;
import android.graphics.Rect;
import android.net.Uri;
import android.view.View;
import android.widget.Button;

import androidx.core.content.FileProvider;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.IdlingRegistry;
import androidx.test.espresso.IdlingResource;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.TestApplication;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.ReceiptImages;

import org.hamcrest.Matcher;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * Runs bundled on-device OCR; only the external photo-picker response is
 * substituted.
 */
@RunWith(AndroidJUnit4.class)
public class ScanReceiptActivityTest {

    private TestApplication testApplication;
    private ActivityScenario<ScanReceiptActivity> scanScenario;
    private UploadIdleResource ocrIdleResource;
    private File receiptPhotoFixture;

    /**
     * Creates isolated fixtures before each test.
     */
    @Before
    public void setUp() {
        testApplication = ApplicationProvider.getApplicationContext();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(testApplication::resetStore);
        Intents.init();
        scanScenario = ActivityScenario.launch(ScanReceiptActivity.class);
        scanScenario.onActivity(
                activity -> {
                    Button uploadButton = activity.findViewById(R.id.btnSelectImage);
                    ocrIdleResource = new UploadIdleResource(uploadButton);
                });
        IdlingRegistry.getInstance().register(ocrIdleResource);
    }

    /**
     * Closes and removes resources owned by this test.
     */
    @After
    public void tearDown() {
        IdlingRegistry.getInstance().unregister(ocrIdleResource);
        InstrumentationRegistry.getInstrumentation().runOnMainSync(ocrIdleResource::close);
        if (scanScenario != null) {
            try {
                scanScenario.moveToState(androidx.lifecycle.Lifecycle.State.DESTROYED);
            } catch (AssertionError ignored) {
                scanScenario.close();
            }
        }
        Intents.release();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            testApplication.getExpenseService().getExpenses().forEach(
                    expense -> ReceiptImages.deleteCopy(testApplication, expense.getReceiptUriString()));
            testApplication.closeStore();
        });
        if (receiptPhotoFixture != null) {
            assertTrue(receiptPhotoFixture.delete());
        }
    }

    /**
     * Acceptance test for #19 and #46. Scan a photo to detect date and total,
     * then reopen the receipt from the saved expense after removing the original.
     */
    @Test
    public void testSavedReceipt_WhenOriginalIsRemoved_ThenExpenseStillShowsReceipt()
            throws Exception {
        returnPhoto("homedepot_receipt_example.png");
        onView(withId(R.id.btnSelectImage)).perform(bringIntoView(), click());
        onView(withId(R.id.detectedPrice)).check(matches(withText("81.61")));
        onView(withId(R.id.detectedDate)).check(matches(withText("2025-12-17")));
        onView(withId(R.id.popupMerchantInput))
                .perform(replaceText("Home Depot"), closeSoftKeyboard());
        onView(withId(R.id.popupSaveExpenseInput)).perform(click());
        onView(withText(R.string.expense_saved_success))
                .inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withText(R.string.ok)).inRoot(isDialog()).perform(click());
        assertTrue(receiptPhotoFixture.delete());
        receiptPhotoFixture = null;
        try (ActivityScenario<ViewExpensesActivity> list
                     = ActivityScenario.launch(ViewExpensesActivity.class)) {
            onView(allOf(
                    withId(R.id.expenseRowMerchant),
                    withText("Home Depot"),
                    isDescendantOfA(hasDescendant(allOf(
                            withId(R.id.expenseRowAmount),
                            withText("$81.61")
                    )))
            )).perform(scrollTo());
            onView(allOf(
                    withId(R.id.expenseRowMerchant),
                    withText("Home Depot"),
                    isDescendantOfA(hasDescendant(allOf(
                            withId(R.id.expenseRowAmount),
                            withText("$81.61")
                    )))
            )).check(matches(isDisplayed()));
            onView(withId(R.id.totalSpentAmount)).check(matches(withText("$118.66")));
            onView(allOf(
                    withId(R.id.expenseRowMerchant),
                    withText("Home Depot"),
                    isDescendantOfA(hasDescendant(allOf(
                            withId(R.id.expenseRowAmount),
                            withText("$81.61")
                    )))
            )).perform(click());
            onView(allOf(withId(R.id.viewExpenseButton), isDisplayed())).perform(click());
            onView(withId(R.id.view_receipt_button)).perform(click());
            onView(withContentDescription(R.string.view_receipt_popup_title))
                    .inRoot(isDialog()).check(matches(isDisplayed()));
        }
    }

    /**
     * Dismissing the photo picker leaves the upload button available.
     */
    @Test
    public void testPickerCancelled_WhenChoosingImage_ThenScannerRemainsUsable() {
        intending(photoPickerIntent())
                .respondWith(new Instrumentation.ActivityResult(Activity.RESULT_CANCELED, null));
        onView(withId(R.id.btnSelectImage)).perform(bringIntoView(), click());
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        onView(withId(R.id.btnSelectImage)).check(matches(isEnabled()));
        onView(withId(R.id.popupSaveExpenseInput)).check(doesNotExist());
    }

    /**
     * Cancelling the OCR review leaves the initial expense total intact.
     */
    @Test
    public void testReviewCancelled_WhenScanningPhoto_ThenDoesNotSaveExpense() throws Exception {
        returnPhoto("homedepot_receipt_example.png");
        onView(withId(R.id.btnSelectImage)).perform(bringIntoView(), click());
        onView(withId(R.id.detectedPrice)).check(matches(withText("81.61")));
        onView(withId(R.id.btnCancel)).perform(click());
        onView(withId(R.id.btnSelectImage)).check(matches(isEnabled()));
        scanScenario.close();
        try (ActivityScenario<ViewExpensesActivity> list
                     = ActivityScenario.launch(ViewExpensesActivity.class)) {
            onView(withId(R.id.totalSpentAmount)).check(matches(withText("$37.05")));
        }
    }

    private ViewAction bringIntoView() {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return isAssignableFrom(View.class);
            }

            @Override
            public String getDescription() {
                return "Bring view into visible bounds";
            }

            @Override
            public void perform(UiController uiController, View view) {
                view.requestRectangleOnScreen(new Rect(0, 0, view.getWidth(), view.getHeight()), true);
                uiController.loopMainThreadUntilIdle();
            }
        };
    }

    /**
     * Polls an observable screen state and notifies Espresso when asynchronous
     * OCR finishes.
     */
    private static final class UploadIdleResource implements IdlingResource {

        private final Button uploadButton;
        private ResourceCallback callback;
        private final Runnable poll
                = new Runnable() {
            /**
             * Notifies Espresso when the upload button is enabled again or
             * schedules another check.
             */
            @Override
            public void run() {
                if (uploadButton.isEnabled()) {
                    if (callback != null) {
                        callback.onTransitionToIdle();
                    }
                } else {
                    uploadButton.postDelayed(this, 50);
                }
            }
        };

        /**
         * Watches the upload button readiness without fixed test sleeps.
         */
        UploadIdleResource(Button uploadButton) {
            this.uploadButton = uploadButton;
        }

        /**
         * Names the resource in Espresso diagnostics.
         */
        @Override
        public String getName() {
            return "Receipt recognition completion";
        }

        /**
         * Uses the upload button as the readiness signal and schedules a check
         * while OCR is busy.
         */
        @Override
        public boolean isIdleNow() {
            boolean idle = uploadButton.isEnabled();
            if (!idle) {
                uploadButton.removeCallbacks(poll);
                uploadButton.postDelayed(poll, 50);
            }
            return idle;
        }

        /**
         * Records the Espresso callback to notify when OCR finishes.
         */
        @Override
        public void registerIdleTransitionCallback(ResourceCallback callback) {
            this.callback = callback;
        }

        /**
         * Removes pending checks when the test finishes.
         */
        void close() {
            uploadButton.removeCallbacks(poll);
        }
    }

    /**
     * Matches the photo-picker intents used across supported Android
     * implementations.
     */
    private Matcher<Intent> photoPickerIntent() {
        return anyOf(
                hasAction("android.provider.action.PICK_IMAGES"),
                hasAction(Intent.ACTION_OPEN_DOCUMENT),
                hasAction("androidx.activity.result.contract.action.PICK_IMAGES"),
                hasAction("com.google.android.gms.provider.action.PICK_IMAGES"));
    }

    /**
     * Publishes an asset through the debug file provider and stubs the picker
     * result with its URI.
     *
     * @param asset the bundled photo to return
     */
    private void returnPhoto(String asset) throws Exception {
        File directory = new File(testApplication.getCacheDir(), "test-receipts");
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IllegalStateException("Could not create the fixture directory");
        }
        receiptPhotoFixture = new File(directory, asset);
        try (InputStream input = testApplication.getAssets().open(asset); FileOutputStream output = new FileOutputStream(receiptPhotoFixture)) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
        }
        Uri uri
                = FileProvider.getUriForFile(
                testApplication,
                testApplication.getPackageName() + ".test.receipts",
                receiptPhotoFixture);
        Intent result = new Intent().setData(uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intending(photoPickerIntent())
                .respondWith(new Instrumentation.ActivityResult(Activity.RESULT_OK, result));
    }

    /**
     * A category created in the review dialog is saved on the expense and
     * displayed in its details.
     */
    @Test
    public void testCategory_WhenAddingInReceiptReview_ThenSavesWithoutActivitySpinnerLookup()
            throws Exception {
        returnPhoto("homedepot_receipt_example.png");
        onView(withId(R.id.btnSelectImage)).perform(bringIntoView(), click());
        onView(withId(R.id.addCategoryScanButton)).perform(click());
        onView(withId(R.id.categoryNameInput))
                .perform(replaceText("Home DIY"), closeSoftKeyboard());
        onView(withText(R.string.category_add_action)).perform(click());
        onView(withId(R.id.popupCategorySpinner))
                .check(matches(hasDescendant(withText("Home DIY"))));
        onView(withId(R.id.popupMerchantInput))
                .perform(replaceText("Hardware"), closeSoftKeyboard());
        onView(withId(R.id.popupSaveExpenseInput)).perform(click());
        onView(withText(R.string.expense_saved_success))
                .inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withText(R.string.ok)).inRoot(isDialog()).perform(click());
        try (ActivityScenario<ViewExpensesActivity> list
                     = ActivityScenario.launch(ViewExpensesActivity.class)) {
            onView(allOf(
                    withId(R.id.expenseRowMerchant),
                    withText("Hardware"),
                    isDescendantOfA(hasDescendant(allOf(
                            withId(R.id.expenseRowAmount),
                            withText("$81.61")
                    )))
            )).perform(scrollTo(), click());
            onView(allOf(withId(R.id.viewExpenseButton), isDisplayed())).perform(click());
            onView(withId(R.id.detailCategory)).check(matches(withText("Home DIY")));
        }
    }
}
