package com.shaikhaklakh.tummygo

import android.animation.ObjectAnimator
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.animation.OvershootInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.shaikhaklakh.tummygo.BaseFoodHubActivity
import com.shaikhaklakh.tummygo.HomeViewModel
import com.shaikhaklakh.tummygo.R
import com.shaikhaklakh.tummygo.data.FoodApi
import com.shaikhaklakh.tummygo.data.FoodHubSession
import com.shaikhaklakh.tummygo.ui.TummyGoNavHost
import com.shaikhaklakh.tummygo.ui.feature.home.HomeScreen
import com.shaikhaklakh.tummygo.ui.feature.menu.add.AddMenuItemScreen
import com.shaikhaklakh.tummygo.ui.feature.menu.image.ImagePickerScreen
import com.shaikhaklakh.tummygo.ui.feature.menu.list.ListMenuItemScreen
import com.shaikhaklakh.tummygo.ui.feature.order_details.OrderDetailsScreen
import com.shaikhaklakh.tummygo.ui.feature.order_list.OrderListScreen
import com.shaikhaklakh.tummygo.ui.features.auth.AuthScreen
import com.shaikhaklakh.tummygo.ui.features.auth.login.SignInScreen
import com.shaikhaklakh.tummygo.ui.features.auth.signup.SignUpScreen
import com.shaikhaklakh.tummygo.ui.features.notifications.NotificationsList
import com.shaikhaklakh.tummygo.ui.features.notifications.NotificationsViewModel
import com.shaikhaklakh.tummygo.ui.navigation.AddMenu
import com.shaikhaklakh.tummygo.ui.navigation.AuthScreen
import com.shaikhaklakh.tummygo.ui.navigation.Home
import com.shaikhaklakh.tummygo.ui.navigation.ImagePicker
import com.shaikhaklakh.tummygo.ui.navigation.Login
import com.shaikhaklakh.tummygo.ui.navigation.MenuList
import com.shaikhaklakh.tummygo.ui.navigation.NavRoute
import com.shaikhaklakh.tummygo.ui.navigation.Notification
import com.shaikhaklakh.tummygo.ui.navigation.OrderDetails
import com.shaikhaklakh.tummygo.ui.navigation.OrderList
import com.shaikhaklakh.tummygo.ui.navigation.SignUp
import com.shaikhaklakh.tummygo.ui.theme.Primary
import com.shaikhaklakh.tummygo.ui.theme.TummyGoTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : BaseFoodHubActivity() {
    var showSplashScreen = true

    @Inject
    lateinit var foodApi: FoodApi

    @Inject
    lateinit var session : FoodHubSession


    // Add this state for initial route
    private var initialRoute: NavRoute = AuthScreen


        sealed class BottomNavItem(val route: NavRoute, val icon: Int){

        object Home : BottomNavItem(com.shaikhaklakh.tummygo.ui.navigation.Home, R.drawable.ic_home)
        object Notification : BottomNavItem(com.shaikhaklakh.tummygo.ui.navigation.Notification, R.drawable.ic_notification)
            object Orders : BottomNavItem(OrderList, R.drawable.ic_orders)
            object Menu : BottomNavItem(MenuList, android.R.drawable.ic_menu_more)


    }

    @OptIn(ExperimentalSharedTransitionApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().apply {
            setKeepOnScreenCondition {
                showSplashScreen
            }

            setOnExitAnimationListener { screen ->
                val zoomX = ObjectAnimator.ofFloat(
                    screen.iconView,
                    View.SCALE_X,
                    0.5f,
                    0f
                )
                val zoomY = ObjectAnimator.ofFloat(
                    screen.iconView,
                    View.SCALE_Y,
                    0.5f,
                    0f
                )
                zoomX.duration = 500
                zoomY.duration = 500
                zoomX.interpolator = OvershootInterpolator()
                zoomY.interpolator = OvershootInterpolator()
                zoomX.doOnEnd {
                    screen.remove()
                }
                zoomY.doOnEnd {
                    screen.remove()
                }
                zoomY.start()
                zoomX.start()
            }
        }


        super.onCreate(savedInstanceState)

        //validateTokenAndSetRoute()

        enableEdgeToEdge()
        setContent {
            TummyGoTheme {

                val shouldShowBottomNav = remember {
                    mutableStateOf(false)
                }

                val navItems = listOf(
                    BottomNavItem.Home,
                    BottomNavItem.Notification,
                    BottomNavItem.Orders,
                    BottomNavItem.Menu
                )

                val navController = rememberNavController()
                val notificationViewModel: NotificationsViewModel = hiltViewModel()
                val unreadCount = notificationViewModel.unreadCount.collectAsStateWithLifecycle()

                LaunchedEffect(key1 = true) {

                    viewModel.event.collectLatest {
                        when (it) {
                            is HomeViewModel.HomeEvent.NavigateToOrderDetail -> {
                                navController.navigate(OrderDetails(it.orderId))
                            }
                        }
                    }
                }

                Scaffold(modifier = Modifier.fillMaxSize(),
                    bottomBar = {

                        val currentRoute = navController.currentBackStackEntryAsState().value?.destination

                        AnimatedVisibility(visible = shouldShowBottomNav.value) {
                            NavigationBar(
                                containerColor = Color.White
                            ){
                                navItems.forEach{item->

                                    val selected = currentRoute?.hierarchy?.any {
                                        it.route == item.route::class.qualifiedName
                                    } == true

                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            navController.navigate(item.route)
                                        },
                                        icon = {
                                            Box {

                                                Icon(painter = painterResource(id = item.icon),
                                                    contentDescription = null,
                                                    tint = if (selected) MaterialTheme.colorScheme.primary else Color.Gray,
                                                    modifier = Modifier.align(Alignment.Center))


                                                if(item.route == Notification && unreadCount.value > 0)
                                                {
                                                    ItemCount(unreadCount.value)
                                                }

                                            }

                                        }
                                    )
                                }
                            }

                        }

                    }) { innerPadding ->


                    SharedTransitionLayout {
                        TummyGoNavHost(
                            navController = navController,
                            startDestination = if (session.getToken() != null) Home else AuthScreen,
                            modifier = Modifier.padding(innerPadding),
                        ) {
                            composable<SignUp> {
                                shouldShowBottomNav.value = false
                                SignUpScreen(navController)
                            }
                            composable<AuthScreen> {
                                shouldShowBottomNav.value = false
                                AuthScreen(navController,false)
                            }
                            composable<Login> {
                                shouldShowBottomNav.value = false
                                SignInScreen(navController,false)
                            }
                            composable<Home> {
                                shouldShowBottomNav.value = true
                                HomeScreen(navController)
                            }


                            composable<Notification>(){
                                SideEffect {
                                    shouldShowBottomNav.value = true
                                }
                                NotificationsList(navController,notificationViewModel)
                            }

                            composable<OrderList>{
                                shouldShowBottomNav.value = false
                                OrderListScreen(navController)
                            }

                            composable<OrderDetails>{
                                shouldShowBottomNav.value = false
                                val orderId = it.toRoute<OrderDetails>().orderId
                                OrderDetailsScreen(orderId,navController)
                            }

                            composable<MenuList>{
                                shouldShowBottomNav.value = true
                                ListMenuItemScreen(navController,this)

                            }

                            composable<AddMenu>{
                                shouldShowBottomNav.value = false
                                AddMenuItemScreen(navController)

                            }

                            composable<ImagePicker>{
                                shouldShowBottomNav.value = false
                                ImagePickerScreen(navController)

                            }



                        }
                    }



                }
            }
        }

        if (::foodApi.isInitialized) {
            Log.d("MainActivity", "Food Api initialize")
        }

        CoroutineScope(Dispatchers.Main).launch {
            delay(2000) // simulate loading or job
            showSplashScreen = false
            processIntent(intent, viewModel)
        }

    }




    /*
    private fun validateTokenAndSetRoute() {
        if (session.getToken() != null) {
            // Validate token with backend
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val response = foodApi.validateToken()
                    withContext(Dispatchers.Main) {
                        if (response.isSuccessful) {
                            initialRoute = Home
                        } else {
                            session.clearToken()
                            initialRoute = AuthScreen
                        }
                        showSplashScreen = false
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        session.clearToken()
                        initialRoute = AuthScreen
                        showSplashScreen = false
                    }
                }
            }
        } else {
            initialRoute = AuthScreen
            CoroutineScope(Dispatchers.Main).launch {
                delay(2000)
                showSplashScreen = false
            }
        }
    }

     */


}



@Composable
fun RestaurantHomeScreen(navController: NavHostController, scope: AnimatedContentScope)
{
    Box(modifier = Modifier.fillMaxSize())
    {
        Text(text = "Home")
    }
}


@Composable
fun BoxScope.ItemCount(count: Int)
{
    Box(modifier = Modifier
        .offset(x = 10.dp, y = (-12).dp)
        .size(20.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
        .align(Alignment.TopEnd),
        contentAlignment = Alignment.Center){
        Text(
            text = "${count}",
            color = Primary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}


@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    TummyGoTheme {

    }
}