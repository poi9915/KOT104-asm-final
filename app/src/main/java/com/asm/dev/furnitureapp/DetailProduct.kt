package com.asm.dev.furnitureapp

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.graphics.toColorInt
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.asm.dev.furnitureapp.ViewModels.CartState
import com.asm.dev.furnitureapp.ViewModels.CartViewModel
import com.asm.dev.furnitureapp.ViewModels.ProductViewModel
import com.asm.dev.furnitureapp.models.Product

@Composable
fun DetailsProduct(
    navController: NavController, 
    productId: String = "", 
    productViewModel: ProductViewModel = viewModel(),
    cartViewModel: CartViewModel = viewModel()
) {
    val context = LocalContext.current
    
    LaunchedEffect(productId) {
        if (productId.isNotEmpty()) {
            productViewModel.getProductById(productId)
        }
    }

    val selectedProduct by productViewModel.selectedProduct.collectAsState()

    var quantity by remember { mutableStateOf(1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        if (selectedProduct != null) {
            val product = selectedProduct!!
            Custom(navController, product)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = 20.dp, start = 20.dp, top = 10.dp),
                verticalArrangement = Arrangement.SpaceAround
            ) {
                Text(
                    text = product.name,
                    fontSize = 24.sp,
                    fontWeight = FontWeight(500),
                    fontFamily = FontFamily(Font(R.font.gelasio_bold))
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "\$ ${product.price}",
                        fontSize = 30.sp,
                        fontWeight = FontWeight(700),
                        fontFamily = FontFamily(Font(R.font.nunitosans_7pt_condensed_bold))
                    )
                    Row(
                        modifier = Modifier.width(113.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(color = Color("#E0E0E0".toColorInt()))
                                .clickable { 
                                    if(quantity < 99) quantity++
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.add),
                                contentDescription = null,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = if (quantity < 10) "0$quantity" else quantity.toString(),
                            fontSize = 18.sp,
                            fontWeight = FontWeight(700),
                            fontFamily = FontFamily(
                                Font(R.font.nunitosans_7pt_condensed_bold)
                            )
                        )
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(color = Color("#E0E0E0".toColorInt()))
                                .clickable { 
                                    if(quantity > 1) quantity--
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.apart),
                                contentDescription = null,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
                Row(modifier = Modifier.width(200.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.star),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "${product.rating}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight(700),
                        fontFamily = FontFamily(
                            Font(R.font.nunitosans_7pt_condensed_bold)
                        ),
                        modifier = Modifier.padding(7.dp)
                    )
                    Text(
                        text = "(${product.reviewCount} reviews)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight(500),
                        color = Color("#808080".toColorInt()),
                        fontFamily = FontFamily(
                            Font(R.font.nunitosans_7pt_condensed_bold)
                        ),
                        modifier = Modifier.padding(start = 15.dp).clickable {
                            navController.navigate("rating")
                        }
                    )
                }
                Text(
                    text = if(product.description.isNotEmpty()) product.description else "Minimal Stand is made of by natural wood. The design that is very simple and minimal. This is truly one of the best furnitures in any family for now. With 3 different colors, you can easily select the best match for your home.",
                    fontSize = 15.sp,
                    textAlign = TextAlign.Justify,
                    fontWeight = FontWeight(500),
                    color = Color("#606060".toColorInt()),
                    fontFamily = FontFamily(
                        Font(R.font.nunitosans_7pt_condensed_light)
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .size(60.dp)
                            .shadow(elevation = 2.dp, RoundedCornerShape(8.dp))
                            .background(color = Color("#F5F5F5".toColorInt())),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.marker),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .padding(7.dp)
                            .width(270.dp)
                            .height(60.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF242424))
                            .clickable(onClick = {
                                cartViewModel.addToCart(product, quantity)
                                Toast.makeText(context, "Added to cart!", Toast.LENGTH_SHORT).show()
                                navController.navigate("cart") // Navigate to cart screen
                            })
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Add to cart",
                                color = Color.White,
                                fontFamily = FontFamily(Font(R.font.nunitosans_7pt_condensed_light)),
                                fontWeight = FontWeight(600),
                                fontSize = 17.sp
                            )
                        }
                    }
                }
            }
        } else {
             Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
fun Custom(navController: NavController, product: Product) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(390.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box {

                }
                
                if (product.imageUrl.isNotEmpty()) {
                     AsyncImage(
                        model = product.imageUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .width(330.dp)
                            .fillMaxHeight()
                            .shadow(
                                elevation = 2.dp,
                                shape = RoundedCornerShape(bottomStart = 52.dp)
                            )
                            .zIndex(1f),
                        contentScale = ContentScale.FillBounds
                    )
                } else {
                    Image(
                        painter = painterResource(id = if(product.image != 0) product.image else R.drawable.imagedetails),
                        contentDescription = null,
                        modifier = Modifier
                            .width(330.dp)
                            .fillMaxHeight()
                            .shadow(
                                elevation = 2.dp,
                                shape = RoundedCornerShape(bottomStart = 52.dp)
                            )
                            .zIndex(1f),
                        contentScale = ContentScale.FillBounds
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .width(130.dp)

                .fillMaxHeight()
        ) {
            Column (modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally){
                Row(
                    modifier = Modifier
                        .size(45.dp)
                        .clickable { navController.navigateUp() }
                        .background(color = Color.White, RoundedCornerShape(14.dp))
                        .shadow(
                            elevation = 0.dp,
                            shape = RoundedCornerShape(14.dp),
                            clip = true
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.arrowback),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column (modifier = Modifier
                    .height(192.dp)
                    .shadow(
                        elevation = 4.dp,
                        shape = RoundedCornerShape(40.dp),
                        clip = true
                    )
                    .width(64.dp)
                    .background(Color.White, shape = RoundedCornerShape(40.dp)),
                    verticalArrangement = Arrangement.SpaceEvenly,
                    horizontalAlignment = Alignment.CenterHorizontally
                ){
                    Image(painter = painterResource(id = R.drawable.color1), contentDescription = null, modifier = Modifier.size(34.dp))
                    Image(painter = painterResource(id = R.drawable.color2), contentDescription = null, modifier = Modifier.size(34.dp))
                    Image(painter = painterResource(id = R.drawable.color3), contentDescription = null, modifier = Modifier.size(34.dp))
                }

                Row{

                }
            }

        }
    }
}
