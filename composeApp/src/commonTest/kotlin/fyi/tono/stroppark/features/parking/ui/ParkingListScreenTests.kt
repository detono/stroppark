@file:OptIn(ExperimentalTestApi::class)

package fyi.tono.stroppark.features.parking.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.swipeDown
import fyi.tono.stroppark.core.location.LocationPermissionState
import fyi.tono.stroppark.core.network.dto.GhentCoordinatesDto
import fyi.tono.stroppark.fakes.FakeLocationPermissionService
import fyi.tono.stroppark.fakes.FakeLocationService
import fyi.tono.stroppark.fakes.FakeParkingRepository
import fyi.tono.stroppark.features.chargers.ui.screens.ChargerListScreen
import fyi.tono.stroppark.features.core.ui.BaseUiTests
import fyi.tono.stroppark.features.core.ui.setContentWithSnackbar
import fyi.tono.stroppark.features.parking.domain.ParkingFilter
import fyi.tono.stroppark.features.parking.domain.ParkingLocation
import fyi.tono.stroppark.features.parking.ui.screens.ParkingListScreen
import fyi.tono.stroppark.features.parking.ui.screens.ParkingListScreenContent
import org.koin.core.context.loadKoinModules
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ParkingListScreenTest: BaseUiTests() {

  private val testSpots = listOf(
    ParkingLocation(
      id = "1",
      name = "Vrijdagmarkt",
      operator = "Stad Gent",
      availableCapacity = 150,
      totalCapacity = 400,
      open = true,
      free = false,
      lez = true,
      latitude = 51.0560,
      longitude = 3.7250
    ),
    ParkingLocation(
      id = "2",
      name = "Sint-Pietersplein",
      operator = "Stad Gent",
      availableCapacity = 0,
      totalCapacity = 700,
      open = true,
      free = true,
      lez = false,
      latitude = 51.0416,
      longitude = 3.7271
    )
  )

  private fun makeParking(
    id: String,
    name: String,
    latitude: Double,
    longitude: Double,
  ) = ParkingLocation(
    id = id,
    name = name,
    operator = "Stad Gent",
    availableCapacity = 0,
    totalCapacity = 700,
    open = true,
    free = true,
    lez = false,
    latitude = latitude,
    longitude = longitude
  )

  @Test
  fun `shows loading spinner when isLoading is true and list is empty`() = runComposeUiTest {
    setContent {
      ParkingListScreenContent(
        uiState = ParkingUiState(isLoading = true, parkingSpots = emptyList()),
        onAction = {}
      )
    }

    onNodeWithTag(ParkingTestTags.LOADING_SPINNER).assertIsDisplayed()
  }

  @Test
  fun `shows error message when error exists and list is empty`() = runComposeUiTest {
    val errorMsg = "Database locked."
    setContent {
      ParkingListScreenContent(
        uiState = ParkingUiState(isLoading = false, errorMessage = errorMsg, parkingSpots = emptyList()),
        onAction = {}
      )
    }

    onNodeWithText(errorMsg).assertIsDisplayed()
  }

  @Test
  fun `renders parking cards correctly with capacity labels`() = runComposeUiTest {
    setContentWithSnackbar {
      ParkingListScreenContent(
        uiState = ParkingUiState(isLoading = false, parkingSpots = testSpots),
        onAction = {}
      )
    }

    onNodeWithTag(ParkingTestTags.PARKING_LIST).assertIsDisplayed()
    onNodeWithTag(ParkingTestTags.CHIP_ROW).assertIsDisplayed()


    onNodeWithText("Vrijdagmarkt").assertIsDisplayed()
    onNodeWithText("Available").assertIsDisplayed()

    onNodeWithTag("1.${ParkingFilter.LEZ.name}", true).assertIsDisplayed()

    onNodeWithText("Sint-Pietersplein").assertIsDisplayed()
    onNodeWithText("Full").assertIsDisplayed()
    onNodeWithTag("2.${ParkingFilter.FREE.name}", true).assertIsDisplayed()
  }

  @Test
  fun `chips only shows free with free filter active`() = runComposeUiTest {
    val uiState = ParkingUiState(
      isLoading = false,
      parkingSpots = testSpots,
      activeFilters = setOf(ParkingFilter.FREE)
    )

    setContentWithSnackbar {
      ParkingListScreenContent(uiState = uiState, onAction = {})
    }

    // Sint-Pietersplein is free, so it should be visible
    onNodeWithText("Sint-Pietersplein").assertIsDisplayed()
    // Vrijdagmarkt is NOT free, so the UI should filter it out
    onNodeWithText("Vrijdagmarkt").assertDoesNotExist()
  }
  @Test
  fun `chip row only shows free if there are actually free`() = runComposeUiTest {
    val uiState = ParkingUiState(
      isLoading = false,
      parkingSpots = testSpots,
      activeFilters = setOf()
    )

    setContentWithSnackbar {

      ParkingListScreenContent(uiState = uiState, onAction = {})

    }

    onNodeWithTag(ParkingFilter.FREE.name).assertExists()
  }

  @Test
  fun `card shows EV chip only for garages with chargers`() = runComposeUiTest {
    val spots = listOf(testSpots[0].copy(evChargers = 12, evMaxPowerKw = 22), testSpots[1])

    setContentWithSnackbar {
      ParkingListScreenContent(uiState = ParkingUiState(isLoading = false, parkingSpots = spots), onAction = {})
    }

    onNodeWithTag("1.${ParkingFilter.EV_CHARGING.name}", true).assertIsDisplayed()
    onNodeWithTag("2.${ParkingFilter.EV_CHARGING.name}", true).assertDoesNotExist()
  }

  @Test
  fun `EV charging filter only shows garages with chargers`() = runComposeUiTest {
    val spots = listOf(testSpots[0].copy(evChargers = 12, evMaxPowerKw = 22), testSpots[1])

    setContentWithSnackbar {
      ParkingListScreenContent(
        uiState = ParkingUiState(isLoading = false, parkingSpots = spots, activeFilters = setOf(ParkingFilter.EV_CHARGING)),
        onAction = {}
      )
    }

    onNodeWithTag(ParkingFilter.EV_CHARGING.name).assertExists()
    onNodeWithText("Vrijdagmarkt").assertIsDisplayed()
    onNodeWithText("Sint-Pietersplein").assertDoesNotExist()
  }

  @Test
  fun `EV charging filter is hidden when no garage has chargers`() = runComposeUiTest {
    setContentWithSnackbar {
      ParkingListScreenContent(uiState = ParkingUiState(isLoading = false, parkingSpots = testSpots), onAction = {})
    }

    onNodeWithTag(ParkingFilter.EV_CHARGING.name).assertDoesNotExist()
  }

  @Test
  fun `chip row doesnt show free if there are none free`() = runComposeUiTest {
    val uiState = ParkingUiState(
      isLoading = false,
      parkingSpots = testSpots.filterNot { it.free },
      activeFilters = setOf()
    )

    setContentWithSnackbar {
      ParkingListScreenContent(uiState = uiState, onAction = {})
    }

    onNodeWithTag(ParkingFilter.FREE.name).assertDoesNotExist()
  }

  @Test
  fun `clicking filter chip fires ToggleFilter action`() = runComposeUiTest {
    var capturedAction: ParkingAction? = null

    val uiState = ParkingUiState(
      isLoading = false,
      parkingSpots = testSpots,
      activeFilters = setOf(ParkingFilter.FREE)
    )

    setContentWithSnackbar {
      ParkingListScreenContent(uiState = uiState, onAction = { capturedAction = it })
    }

    onNodeWithTag(ParkingFilter.FREE.name).performClick()

    assertTrue(capturedAction is ParkingAction.ToggleFilter)
    assertEquals(ParkingFilter.FREE, (capturedAction as ParkingAction.ToggleFilter).filter)
  }

  @Test
  fun `clicking LEZ untoggles Avoid LEZ`() = runComposeUiTest {
    val capturedActions = mutableListOf<ParkingAction>()

    val uiState = ParkingUiState(
      isLoading = false,
      parkingSpots = testSpots,
      activeFilters = setOf(ParkingFilter.AVOID_LEZ)
    )

    setContentWithSnackbar {
      ParkingListScreenContent(uiState = uiState, onAction = { capturedActions.add(it) })
    }

    onNodeWithTag(ParkingFilter.LEZ.name).performClick()

    assertEquals(2, capturedActions.size)

    val firstAction = capturedActions[0] as ParkingAction.ToggleFilter
    val secondAction = capturedActions[1] as ParkingAction.ToggleFilter

    assertEquals(ParkingFilter.LEZ, firstAction.filter)
    assertEquals(ParkingFilter.AVOID_LEZ, secondAction.filter)
  }

  @Test
  fun `clicking parking card triggers navigation with correct URI`() = runComposeUiTest {
    var openedUri: String? = null

    val fakeUriHandler = object : UriHandler {
      override fun openUri(uri: String) { openedUri = uri }
    }

    setContentWithSnackbar {
      CompositionLocalProvider(LocalUriHandler provides fakeUriHandler) {
        ParkingListScreenContent(
          uiState = ParkingUiState(isLoading = false, parkingSpots = listOf(testSpots.first())),
          onAction = {}
        )
      }
    }

    onNodeWithText("Vrijdagmarkt").performClick()

    assertEquals(openedUri?.contains("51.056"), true)
    assertEquals(openedUri?.contains("3.725"), true)
  }

  @Test
  fun `swiping down triggers Refresh action`() = runComposeUiTest {
    var capturedAction: ParkingAction? = null

    val uiState = ParkingUiState(
      isLoading = false,
      parkingSpots = testSpots
    )

    setContentWithSnackbar {
      ParkingListScreenContent(
        uiState = uiState,
        onAction = { capturedAction = it }
      )
    }

    onNodeWithTag(ParkingTestTags.PARKING_LIST)
      .performTouchInput {
        swipeDown()
      }

    assertTrue(capturedAction is ParkingAction.Refresh)
  }

  @Test
  fun `renders filter chips but no cards when list is empty and not loading`() = runComposeUiTest {
    val uiState = ParkingUiState(
      isLoading = false,
      parkingSpots = emptyList(),
      errorMessage = null,
    )

    setContentWithSnackbar {
      ParkingListScreenContent(
        uiState = uiState,
        onAction = {}
      )
    }

    ParkingFilter.entries.forEach {
      onNodeWithTag(it.name).assertDoesNotExist()
    }
    onNodeWithText("Vrijdagmarkt").assertDoesNotExist()
  }

  @Test
  fun `shows rationale dialog when permission is Denied`() = runComposeUiTest {
    val fakeRepo = FakeParkingRepository()
    val fakeLocService = FakeLocationService()
    val fakePermService = FakeLocationPermissionService()

    // Force the permission state to Denied
    fakePermService.state.value = LocationPermissionState.Denied

    val testViewModel = ParkingViewModel(fakeRepo, fakeLocService, fakePermService)

    val testModule = module {
      factory { testViewModel }
    }
    //Overwrite with our module
    loadKoinModules(testModule)

    setContentWithSnackbar {
        ParkingListScreen()
    }

    onNodeWithText("Location needed").assertIsDisplayed()
    onNodeWithText("We need your location to calculate distances to nearby parking.").assertIsDisplayed()
  }

  @Test
  fun `when permission is NotDetermined, RequestLocationPermission action is fired on launch`() = runComposeUiTest {
    val fakeRepo = FakeParkingRepository()
    val fakeLocService = FakeLocationService()
    val fakePermService = FakeLocationPermissionService()


    fakePermService.state.value = LocationPermissionState.NotDetermined
    val testViewModel = ParkingViewModel(fakeRepo, fakeLocService, fakePermService)

    val testModule = module {
      factory { testViewModel }
    }

    loadKoinModules(testModule)

    setContentWithSnackbar {
      ParkingListScreen()
    }

    assertTrue(fakePermService.wasRequestCalled)
  }

  @Test
  fun `when permission is Granted, RequestLocationPermission action is NOT fired on launch`() = runComposeUiTest {
    val fakeRepo = FakeParkingRepository()
    val fakeLocService = FakeLocationService()
    val fakePermService = FakeLocationPermissionService()

    fakePermService.state.value = LocationPermissionState.Granted

    val testViewModel = ParkingViewModel(fakeRepo, fakeLocService, fakePermService)

    val testModule = module {
      factory { testViewModel }
    }

    loadKoinModules(testModule)

    setContentWithSnackbar {
      ParkingListScreen()
    }

    assertFalse(fakePermService.wasRequestCalled, "Permission should NOT have been requested")
  }

  @Test
  fun `chargers are sorted by distance once the user allows location permission`() = runComposeUiTest {
    val fakeRepo = FakeParkingRepository()
    val fakeLocService = FakeLocationService()
    val fakePermService = FakeLocationPermissionService()

    fakePermService.state.value = LocationPermissionState.NotDetermined
    fakeLocService.mockLocation = GhentCoordinatesDto(51.0543, 3.7174)

    val parking = listOf(
      makeParking(
        id = "1",
        name = "Far away",
        latitude = 51.10,
        longitude = 3.80
      ),
      makeParking(
        id = "3",
        name = "Nearby",
        latitude = 51.0544,
        longitude = 3.7175
      ),
      makeParking(
        id = "2",
        name = "Medium",
        latitude = 51.06,
        longitude = 3.73
      ),
    )

    val testViewModel = ParkingViewModel(
      fakeRepo,
      fakeLocService,
      fakePermService
    )

    fakeRepo.dbFlow.emit(parking)

    val testModule = module {
      factory { testViewModel }
    }

    loadKoinModules(testModule)

    setContentWithSnackbar {
      ParkingListScreen()
    }
    waitForIdle()

    assertEquals(3, testViewModel.uiState.value.parkingSpots.size)
    assertEquals("Far away", testViewModel.uiState.value.parkingSpots[0].name, "without location should be first")
    assertEquals("Nearby", testViewModel.uiState.value.parkingSpots[1].name, "without location should be second")
    assertEquals("Medium", testViewModel.uiState.value.parkingSpots[2].name, "without location should be last")

    fakePermService.state.value = LocationPermissionState.Granted
    waitForIdle()

    assertEquals("Far away", testViewModel.uiState.value.parkingSpots[2].name, "with location far away should be last")
    assertEquals("Nearby", testViewModel.uiState.value.parkingSpots[0].name, "with location nearby should be first")
    assertEquals("Medium", testViewModel.uiState.value.parkingSpots[1].name, "with location medium should be second")
  }
}