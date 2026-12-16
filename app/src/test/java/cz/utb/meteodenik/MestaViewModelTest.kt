package cz.utb.meteodenik

import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.ui.mesta.MestaViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MestaViewModelTest {

    private val testovaciDispatcher = StandardTestDispatcher()

    /** viewModelScope běží na Dispatchers.Main, který na JVM neexistuje.
     *  Bez této náhrady test nespadne výjimkou, ale viewModelScope (lifecycle 2.11) poběží mimo testovací frontu a test selže na assertEquals. */
    @Before
    fun pred() = Dispatchers.setMain(testovaciDispatcher)
    @After
    fun po() = Dispatchers.resetMain()

    @Test
    fun `pri chybe site se do stavu dostane duvod selhani`() = runTest {
        val fake = FakeMeteoRepository()
        fake.chybaObnovy = DuvodSelhani.BEZ_PRIPOJENI
        val viewModel = MestaViewModel(fake, FakeNastaveni())

        // Sběratel je nutný: bez něj WhileSubscribed proud vůbec nespustí.
        val odber = launch { viewModel.uiState.collect { } }
        runCurrent()

        assertEquals(DuvodSelhani.BEZ_PRIPOJENI, viewModel.uiState.value.chyba)
        assertFalse(viewModel.uiState.value.nacitaSe)
        assertEquals(1, fake.pocetObnov)
        odber.cancel()
    }
}
