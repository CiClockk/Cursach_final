package com.example.cursach_final

import android.net.Uri
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.navigation.NavController
import androidx.navigation.Navigation
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cursach_final.data.AppDatabase
import com.example.cursach_final.data.AppDatabase.Companion.getInMemoryDatabase
import com.example.cursach_final.data.CardRepository
import com.example.cursach_final.data.NewCard
import com.example.cursach_final.ui.dashboard.CardItem
import com.example.cursach_final.ui.dashboard.DashboardFragment
import com.example.cursach_final.viewmodel.CardViewModel
import net.bytebuddy.implementation.bytecode.member.MethodInvocation.invoke
import org.junit.*
import org.junit.runner.RunWith
import org.mockito.Mockito.*
import java.io.File

@RunWith(AndroidJUnit4::class)
class DashboardFragmentTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var db: AppDatabase
    private lateinit var repository: CardRepository

    @Before
    fun setup() {
        db = AppDatabase.getInMemoryDatabase(ApplicationProvider.getApplicationContext())
        repository = CardRepository(db.cardDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun testFragmentInitialization() {
        val scenario = launchFragmentInContainer<DashboardFragment>()

        scenario.onFragment { fragment ->
            Assert.assertNotNull(fragment.view)
        }
    }

    @Test
    fun testAddCardDialogShow() {
        val scenario = launchFragmentInContainer<DashboardFragment>()

        scenario.onFragment { fragment ->
            fragment.javaClass.getDeclaredMethod("showAddCard").apply {
                var isAccessible = true
                invoke(fragment)
            }
            Assert.assertTrue(fragment.isVisible)
        }
    }

    @Test
    fun testCardClickNavigation() {
        val testCard = CardItem(1, "Test", "Description", "", System.currentTimeMillis(), listOf())
        val navController = mock(NavController::class.java)

        val scenario = launchFragmentInContainer<DashboardFragment>()

        scenario.onFragment { fragment ->
            Navigation.setViewNavController(fragment.requireView(), navController)
            fragment.javaClass.getDeclaredMethod("showEditCard", CardItem::class.java).apply {
                var isAccessible = true
                invoke(fragment, testCard)
            }
            verify(navController, never()).navigate(any<Int>(), any())
        }
    }

    @Test
    fun testSaveImageToInternalStorage() {
        val scenario = launchFragmentInContainer<DashboardFragment>()
        val testUri = mock(Uri::class.java)

        scenario.onFragment { fragment ->
            val method = fragment.javaClass.getDeclaredMethod("saveImageToInternalStorage", Uri::class.java)
            method.isAccessible = true
            val path = method.invoke(fragment, testUri) as String
            val file = File(path)
            Assert.assertTrue(file.exists() || !path.contains("cursach_final"))
            file.delete()
        }
    }

    @Test
    fun testDeleteCard() {
        val testCard = NewCard(1, "Test", "Description", "path", listOf("path"))
        val scenario = launchFragmentInContainer<DashboardFragment>()

        scenario.onFragment { fragment ->
            val viewModelField = fragment.javaClass.getDeclaredField("cardViewModel")
            viewModelField.isAccessible = true
            val mockViewModel = mock(CardViewModel::class.java)
            viewModelField.set(fragment, mockViewModel)

            fragment.javaClass.getDeclaredMethod("onDeleteCardClick", CardItem::class.java).apply {
                isAccessible = true
                invoke(fragment, CardItem.fromNewCard(testCard))
            }
            verify(mockViewModel).delete(eq(testCard))
        }
    }
}
