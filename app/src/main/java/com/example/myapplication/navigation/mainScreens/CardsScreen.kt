package com.example.myapplication.navigation.mainScreens

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.R
import com.example.myapplication.navigation.mainScreens.viewModels.CardsScreenViewModel
import com.example.myapplication.network.requests.ChangePINRequest
import io.github.fornewid.placeholder.material3.placeholder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class CardsScreen {
  @OptIn(ExperimentalMaterial3Api::class)
  @RequiresApi(Build.VERSION_CODES.O)
  @SuppressLint("FrequentlyChangingValue")
  @Composable
  fun CreditCards(viewModel: CardsScreenViewModel = viewModel()) {
    val coroutineScope = rememberCoroutineScope()
      val scroll = rememberScrollState()
    val lazyState = rememberLazyListState()

      LaunchedEffect(this){
          viewModel.getCards()
          snapshotFlow { viewModel.isSuccess.value }.collect {
              lazyState.scrollToItem(0)
          }
      }
      PullToRefreshBox(
          isRefreshing = viewModel.isRefreshing.value,
          onRefresh = {
              coroutineScope.launch {
                  viewModel.isRefreshing.value = true
                  viewModel.getCards()
                  delay(1500)
                  viewModel.isRefreshing.value = false
              }
          }
      ){
          Column(
              modifier = Modifier
                  .background(color = MaterialTheme.colorScheme.background)
                  .verticalScroll(scroll)
                  .fillMaxHeight()
          ) {
              LazyRow(
                  state = lazyState,
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                  modifier = Modifier
                      .padding(top = 16.dp)
                      .background(color = MaterialTheme.colorScheme.primaryContainer)
                      .fillMaxWidth()
                      .height(275.dp)
              )
              {


                  items(viewModel.cards.size) { index ->
                      if (viewModel.cards.isNotEmpty()) {
                          Box {
                              CreditCard(

                                  last4nums = viewModel.cards[index].card_number,
                                  month = viewModel.cards[index].exp_month,
                                  year = viewModel.cards[index].exp_year,
                                  lazyState = lazyState,
                                  index = index,
                                  viewModel
                              )
                          }
                      }
                  }
                  item(key = "Future card") {
                      Box(
                          modifier = Modifier
                              .clip(MaterialTheme.shapes.medium)
                              .background(Color.Black)
                              .height(100.dp)
                              .width(LocalWindowInfo.current.containerSize.height.dp),
                          contentAlignment = Alignment.Center
                      ) {
                          Text(
                              "Your future card",
                              style = MaterialTheme.typography.headlineSmall,
                              color = Color.White
                          )
                      }
                  }

              }
              if (viewModel.isSuccess.value)
                  AutoScroll(lazyState)
              if (!viewModel.cards.isNullOrEmpty() && lazyState.layoutInfo.visibleItemsInfo.firstOrNull()?.key!= "Future card") {
                  Box(
                      modifier = Modifier
                          .fillMaxWidth()
                          .background(MaterialTheme.colorScheme.background),
                      contentAlignment = Alignment.Center

                  )
                  {
                      Text(
                          "Action with card ${viewModel.cards[lazyState.firstVisibleItemIndex].card_name}",
                          style = MaterialTheme.typography.titleLarge

                      )
                  }
              }
              ColumnWithActions(lazyState, viewModel)

          }
      }
        }



  @Composable
  private fun AutoScroll(lazyState: LazyListState) {
      LaunchedEffect(lazyState.isScrollInProgress){
      snapshotFlow { lazyState.isScrollInProgress }.collect { isScroll ->
        if(!isScroll && lazyState.layoutInfo.visibleItemsInfo.isNotEmpty()){
          var item = lazyState.layoutInfo.visibleItemsInfo.first()
            if (lazyState.firstVisibleItemScrollOffset >= item.size / 2 && lazyState.canScrollForward) // if half of item is outside from screen so:
            //  if (lazyState.layoutInfo.totalItemsCount - 1 != lazyState.firstVisibleItemIndex)//if isn't last so go next
              lazyState.animateScrollToItem(lazyState.firstVisibleItemIndex + 1)
            else
              lazyState.animateScrollToItem(lazyState.firstVisibleItemIndex) // else go to last item
//            else
//              lazyState.firstVisibleItemIndex// go to last item

        }
      }
          }
    }
  }

  @Composable
  fun ColumnWithActions(lazyState: LazyListState, viewModel: CardsScreenViewModel) {
    var dialog by remember { mutableStateOf(ActionButtonDialog.None) }
    Column(
      modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .clickable(onClick ={

                    })

        ){
            ActionButton(
                painterResource(R.drawable.ic_block), "Block card",
                {
                    dialog = ActionButtonDialog.BlockCard
                })
        }
      ActionButton(painterResource(R.drawable.ic_addcard), "Add card") {
          dialog = ActionButtonDialog.AddCard
      }
        ActionButton(painterResource(R.drawable.ic_namecard), "Name card") {
            dialog = ActionButtonDialog.NameCard
        }
        ActionButton(painterResource(R.drawable.ic_pincode), "Change cards PIN-Code") {
            dialog =
                ActionButtonDialog.ChangePinCode
        }
        ActionButton(
          painterResource(R.drawable.ic_visibility),
          "Show card info") {

        }//TODO make request to server and show info about card
      when(dialog){
            ActionButtonDialog.BlockCard -> Dialog({ dialog = ActionButtonDialog.None}){
              BlockCardDialog({ dialog = ActionButtonDialog.None }, {
                  viewModel.BlockCard(lazyState.firstVisibleItemIndex)
                  dialog = ActionButtonDialog.None
              })
            }
            ActionButtonDialog.AddCard -> {
              Dialog({dialog = ActionButtonDialog.None}) {
                AddCardDialog({ dialog = ActionButtonDialog.None }, {
                    viewModel.AddCard()
                    dialog = ActionButtonDialog.None
                })
              }
            }// TODO Make request to server and refresh list of cards
            ActionButtonDialog.NameCard ->  Dialog(onDismissRequest = {dialog = ActionButtonDialog.None}){
                    NameCardDialog({ dialog = ActionButtonDialog.None }, { name ->
                        viewModel.nameCard(name, lazyState.firstVisibleItemIndex)
                        dialog = ActionButtonDialog.None
                    })
                }
            // TODO Make request to give nickname to card and refresh screen
            ActionButtonDialog.ChangePinCode -> Dialog({dialog = ActionButtonDialog.None}){
                ChangePinCodeDialog(
                    {dialog = ActionButtonDialog.None},
                    {index : Int, pinRequest : ChangePINRequest ->
                    viewModel.changePinCode(pinRequest, index)
                    dialog = ActionButtonDialog.None

                },lazyState
                    )
            }
        else->{}
          }
      }
    }

@Composable
fun NameCardDialog(onCancel: () -> Unit, onConfirm: (name : String) -> Unit) {
    var name by remember { mutableStateOf("") }
    Card {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .padding(vertical = 25.dp)

        )
        {
            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ){
                Icon(
                    painterResource(R.drawable.ic_namecard),
                    null
                )
                Spacer(
                    modifier = Modifier.height(16.dp)
                )
                Text("Naming card", style = MaterialTheme.typography.titleLarge)
            }
            Column(
                Modifier.padding(25.dp)
            ){
                Text(
                    "Do you want to give a nickname to your card?",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(28.dp)
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = {name = it},
                    label = { Text("Input nickname") },
                    singleLine = true,

                )
            }

            ConfirmAndCancelButtons(onCancel = { onCancel() }, onConfirm = { onConfirm(name) })

        }
    }
}

@Composable
  fun AddCardDialog(onCancel: () -> Unit, onConfirm: () -> Unit) {
    Card {
      Column(
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
          .padding(vertical = 25.dp)

      )
      {
        Column(
          modifier = Modifier
            .fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally
        ){
          Icon(
            painterResource(R.drawable.ic_addcard),
            null
          )
          Text("Adding Card", style = MaterialTheme.typography.titleLarge)
        }
        Text(
          "Are you sure that you want add a card?", style = MaterialTheme.typography.bodyLarge,
          modifier = Modifier.padding(28.dp)
        )
        ConfirmAndCancelButtons(onCancel = { onCancel() }, onConfirm = { onConfirm() })

      }
    }
  }


  @Composable
  fun ChangePinCodeDialog(onCancel: () -> Unit, onConfrim: (Int, ChangePINRequest) -> Unit, index: LazyListState) {

      var lastPin by remember { mutableStateOf("") }
      var newPin by remember { mutableStateOf("") }
      Card {
      Column(
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
          .padding(vertical = 25.dp, horizontal = 16.dp)

      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally

        ) {
          Icon(
            painterResource(R.drawable.ic_pincode),
            null,
            modifier = Modifier.padding(16.dp)
          )
          Text(
            "Change PIN-Code",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(25.dp)
          )
          Text(
            "Please input your last PIN to change it",
            style = MaterialTheme.typography.bodyLarge
          )
        }
        Column(
          modifier = Modifier
              .padding(top = 40.dp)
              .fillMaxWidth()
        ) {

          OutlinedTextField(
            value = lastPin,
            onValueChange = { lastPin = if (it.length <= 4) it else lastPin },
            label = { Text("Input your PIN") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
              keyboardType = KeyboardType.Number
            )
          )
          OutlinedTextField(
            value = newPin,
            onValueChange = { newPin = if (it.length <= 4) it else newPin },
            label = { Text("Input your new PIN") },
            modifier = Modifier.fillMaxWidth()
          )
        }
        ConfirmAndCancelButtons(onCancel = { onCancel() }, onConfirm = {
        onConfrim(index.firstVisibleItemIndex, ChangePINRequest(newPin, lastPin))
        })
      }
    }

}

  enum class ActionButtonDialog{
    None,
    BlockCard,
    AddCard,
    NameCard,
    ChangePinCode,
    ShowInfo,
    TurnOver
  }

  @Composable
  fun ActionButton(painterResources: Painter, text: String, onClick: () -> Unit) {

   Box(
     modifier = Modifier.clickable(onClick=onClick)
   ){
      Row(
        modifier = Modifier
            .border(1.dp, MaterialTheme.colorScheme.outline)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(16.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically

      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,

          ) {
          Icon(
            painter = painterResources,
            null,
            modifier = Modifier.padding(end = 16.dp)
          )
          Text(
            text,
            style = MaterialTheme.typography.bodyLarge
          )
        }
        Icon(
          painter = painterResource(R.drawable.ic_addition),
          null,
        )
      }
    }
  }
  @Composable
  fun CreditCard(last4nums: String,
                 month: Int,
                 year: Int,
                 lazyState: LazyListState,
                 index: Int,
                 viewModel: CardsScreenViewModel
  )
  {
    var coroutineScope = rememberCoroutineScope()
    var isFirstSide by remember{ mutableStateOf(true) }
    var isFocused by remember { mutableStateOf(false) }
    LaunchedEffect(lazyState) {
    snapshotFlow { lazyState.firstVisibleItemIndex }.collect { isFocused=(it==index)  }
    }
    var scale = animateFloatAsState(
      targetValue = if(isFocused)
      1f
      else
      0.8f,
      animationSpec = spring(Spring.DampingRatioLowBouncy)
    )
    val rotation =
      animateFloatAsState(
        targetValue =
        if(isFirstSide)
        0f
        else
        180f,
      animationSpec = spring(Spring.DampingRatioLowBouncy)
      )
    Box(
      modifier = Modifier
          .fillMaxWidth(0.8f)
          .graphicsLayer(
              rotationY = rotation.value,
              cameraDistance = 12 * LocalDensity.current.density
          )
          .clickable(
              onClick = // toggle side (first side & second side)
                  {
                      if (isFocused)
                          isFirstSide = !isFirstSide
                      else if (!lazyState.isScrollInProgress)
                          coroutineScope.launch {
                              lazyState.animateScrollToItem(index)
                          }
                  }
          )
          .padding(16.dp)
      ,
      contentAlignment = Alignment.Center
    ) {
      if (rotation.value <= 90f) {
        Image( // background
          painter = painterResource(id = R.drawable.upscale),
          contentDescription = null,
          modifier = Modifier
              .scale(scale.value)
              .graphicsLayer(
                  rotationY = rotation.value,
                  cameraDistance = 12 * LocalDensity.current.density
              )
              .height(200.dp)
              .shadow(15.dp, spotColor = MaterialTheme.colorScheme.onPrimaryContainer)
          ,
          contentScale = ContentScale.Crop,

        )
      } //First side card
      else {
        Image( // background
          painter = painterResource(id = R.drawable.upscalse2),
          contentDescription = null,
          modifier = Modifier
              .scale(scale.value)
              .graphicsLayer(
                  rotationY = rotation.value,
                  cameraDistance = 12 * LocalDensity.current.density,

                  )
              .height(200.dp)
              .shadow(15.dp, spotColor = MaterialTheme.colorScheme.onPrimaryContainer)
          ,
          contentScale = ContentScale.Crop

        )
      } //Seconds Side Card
      if (rotation.value <= 90) {
        Column (
          modifier = Modifier
              .height(150.dp)
              .scale(scale.value),
            horizontalAlignment = Alignment.Start,
          verticalArrangement = Arrangement.Bottom
        )
          {
            NumsOfCard(index,
                last4nums,
                viewModel
                )  //First side card Information
            DateOfCard(month,year) //Second side card Information,29)
          }
      }
      else{
        Row(
          modifier = Modifier
              .graphicsLayer(
                  rotationY = rotation.value

              )
              .scale(scale.value)
              .padding(top = 10.dp)
              .clickable(
                  onClick = {
                      viewModel.getCvc(index)
                  }
              )

        ){
          Text("CVC ") //Second side card Information
            if(viewModel.cardsUI[index].isCvcShowed.value)
                Text("${viewModel.cards[index].cvc}")
            else
            Text("***")
          Box(
            modifier = Modifier.clickable(onClick = {}) // TODO make request to server
          ){
            Icon(
              painterResource(R.drawable.ic_visibility),
              null,
              modifier = Modifier.padding(start = 8.dp)
            )
          }
        }
      }
    }
  }

  @Composable
  fun DateOfCard(month: Int, year: Int) {
    Text("${month}/${year}",
      style = MaterialTheme.typography.titleLarge,
      color=Color.Black)
  }

fun getValidNumbers(nums : String?) : String
{
    if(nums==null)
        return ""
    return nums.chunked(4).joinToString(" ")
}

  @Composable
  fun NumsOfCard(
      index: Int,
      last4nums: String,
      viewModel: CardsScreenViewModel
      ) {
      Box(
          modifier = Modifier.clickable(onClick = {
              viewModel.getNumbers(index)
          })
      ){
          Row(
              verticalAlignment = Alignment.Bottom,
              horizontalArrangement = Arrangement.SpaceBetween,

              ) {
              Text(
                  if (viewModel.cardsUI[index].isNumbersShowed.collectAsState().value == CardStatus.Showed)
                      "${getValidNumbers(viewModel.cards[index].numbers)} "
                  else {
                      "**** **** **** **** "
                  },
                  style = MaterialTheme.typography.headlineSmall,
                  color = Color.Black,
                  modifier = Modifier.placeholder(
                      visible = viewModel.cardsUI[index].isNumbersShowed.collectAsState().value == CardStatus.Loading,
                  )
              )
              Row(
                  verticalAlignment = Alignment.CenterVertically
              ) {
                  Text(
                      "$last4nums ",
                      style = MaterialTheme.typography.headlineSmall,
                      color = Color.Black

                  )
                  if(viewModel.cardsUI[index].isNumbersShowed.collectAsState().value == CardStatus.Showed ){
                      Icon(
                          painter = painterResource(R.drawable.ic_visibility),
                          null,
                          tint = Color.Black,

                          )
                  }
                  else
                  {
                      Icon(
                          painter = painterResource(R.drawable.ic_visibilityoff),
                          null,
                          tint = Color.Black,

                          )
                  }
              }
          } //nums of card
      }
  }

  @Preview(
    showBackground = true,
    showSystemUi = true
  )
  @Composable
  fun CreditCardsPreview() {

  }

@Composable
private fun BlockCardDialog(onCancel: () -> Unit, onConfirm: () -> Unit) {
  Card(
    modifier = Modifier,
    shape = MaterialTheme.shapes.large
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally
      )
      {
        Icon(
          painterResource(R.drawable.ic_block),
          null,
          modifier = Modifier.padding(16.dp)
        )
        Text(
          "Block Card?",
          style = MaterialTheme.typography.titleLarge
        )

      }
      Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
      ){
        Text(
          "Are you sure? We cant recover your card",
          style = MaterialTheme.typography.bodyLarge,
          modifier = Modifier
              .padding(16.dp)
              .fillMaxWidth(0.8f)
        )
      }
      ConfirmAndCancelButtons(onCancel = { onCancel() }, onConfirm = { onConfirm() })
    }
  }
}

@Composable
private fun ConfirmAndCancelButtons(onConfirm: () -> Unit, onCancel: () -> Unit) {
  Row(
    modifier = Modifier
        .fillMaxWidth()
        .padding(24.dp),
    horizontalArrangement = Arrangement.End
  ) {
    Box(
      modifier = Modifier
          .clickable(onClick = { onCancel() }) //TODO make request to server
        .padding(horizontal = 16.dp)
    ) {
      Text(
        "Cancel",
        style = MaterialTheme.typography.titleLarge
      )
    }
    Box(
      modifier = Modifier.clickable(onClick = {onConfirm()})//TODO make request to server
    ) {
      Text(
        "Confirm",
        style = MaterialTheme.typography.titleLarge
      )
    }

  }

}
sealed class CardStatus{
    object Showed : CardStatus()
    object Hidden : CardStatus()
    object Loading : CardStatus()
}