package com.herbalkitchen.cabinets.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.herbalkitchen.cabinets.R
import com.herbalkitchen.cabinets.model.Herb
import com.herbalkitchen.cabinets.model.Recipe
import com.herbalkitchen.cabinets.model.ScanHistoryEntry
import com.herbalkitchen.cabinets.ui.HerbalViewModel
import com.herbalkitchen.cabinets.ui.theme.HerbalBeigeContainer
import com.herbalkitchen.cabinets.ui.theme.HerbalBeigeText
import com.herbalkitchen.cabinets.ui.theme.HerbalCardTextDark
import com.herbalkitchen.cabinets.ui.theme.HerbalCardTextMuted
import com.herbalkitchen.cabinets.ui.theme.HerbalDarkGreen
import com.herbalkitchen.cabinets.ui.theme.HerbalGoldAccent
import com.herbalkitchen.cabinets.ui.theme.HerbalGoldLight

@Composable
fun CabinetScreen(
    viewModel: HerbalViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val herbs by viewModel.cabinetHerbs.collectAsState()
    val recipes by viewModel.recipes.collectAsState()
    val scanHistory by viewModel.scanHistory.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedHerb by remember { mutableStateOf<Herb?>(null) }

    selectedHerb?.let { herb ->
        HerbHistoryDialog(
            herb = herb,
            history = scanHistory.filter { it.name == herb.name },
            onDismiss = { selectedHerb = null }
        )
    }

    if (showAddDialog) {
        AddHerbDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { name, grams ->
                viewModel.addCustomHerb(name, grams)
                Toast.makeText(context, "Added $grams g $name", Toast.LENGTH_SHORT).show()
                showAddDialog = false
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HerbalDarkGreen)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("My cabinet", color = HerbalBeigeText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            IconButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(HerbalGoldAccent)
                    .testTag("add_herb_floating_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add herb", tint = Color.White)
            }
        }

        herbs.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { herb ->
                    HerbCard(
                        herb = herb,
                        onAdd = { viewModel.addHerbQuantity(herb.id, 10) },
                        onRemove = { viewModel.addHerbQuantity(herb.id, -10) },
                        onImage = { selectedHerb = herb },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (row.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Soup and tea ideas", color = HerbalBeigeText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "Browse all",
                color = HerbalGoldLight,
                modifier = Modifier.clickable { viewModel.selectTab("pairing") }
            )
        }

        recipes.forEach { recipe ->
            RecipeCard(recipe = recipe, onToggleAddon = { viewModel.toggleRecipeAddon(recipe.id, it) })
        }
    }
}

@Composable
private fun HerbCard(
    herb: Herb,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    onImage: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(228.dp),
        colors = CardDefaults.cardColors(containerColor = HerbalBeigeContainer),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Image(
                painter = painterResource(herb.imageResId ?: R.drawable.img_hero_herbs),
                contentDescription = herb.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onImage),
                contentScale = ContentScale.Crop
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(herb.name, color = HerbalCardTextDark, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text("${herb.quantityGrams} g", color = HerbalGoldAccent, fontWeight = FontWeight.Bold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SmallRoundButton(Icons.Default.Remove, "Remove", onRemove)
                SmallRoundButton(Icons.Default.Add, "Add", onAdd)
            }
        }
    }
}

@Composable
private fun SmallRoundButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(HerbalDarkGreen.copy(alpha = 0.1f))
    ) {
        Icon(icon, contentDescription = label, tint = HerbalCardTextDark, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun RecipeCard(recipe: Recipe, onToggleAddon: (String) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = HerbalBeigeContainer),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(recipe.name, color = HerbalCardTextDark, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(recipe.description, color = HerbalCardTextMuted, fontSize = 12.sp)
                ChipRow(recipe.ingredients)
                if (recipe.customizable) {
                    Text("Optional add-ons", color = HerbalCardTextDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        recipe.optionalAddons.forEach { addon ->
                            val active = recipe.activeAddons.contains(addon)
                            Text(
                                text = if (active) "$addon -" else "$addon +",
                                color = if (active) HerbalGoldAccent else HerbalCardTextDark,
                                fontSize = 11.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) HerbalGoldAccent.copy(alpha = 0.14f) else HerbalDarkGreen.copy(alpha = 0.06f))
                                    .clickable { onToggleAddon(addon) }
                                    .padding(horizontal = 7.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
            Image(
                painter = painterResource(recipe.imageResId ?: R.drawable.img_hero_herbs),
                contentDescription = recipe.name,
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
private fun ChipRow(items: List<String>) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items.take(3).forEach { item ->
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(HerbalDarkGreen.copy(alpha = 0.08f))
                    .padding(horizontal = 7.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item, color = HerbalCardTextDark, fontSize = 10.sp)
                Icon(Icons.Default.Check, contentDescription = null, tint = HerbalGoldAccent, modifier = Modifier.size(12.dp))
            }
        }
    }
}

@Composable
private fun HerbHistoryDialog(herb: Herb, history: List<ScanHistoryEntry>, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${herb.name} history", color = HerbalCardTextDark, fontWeight = FontWeight.Bold) },
        text = {
            if (history.isEmpty()) {
                Text("No scans recorded yet.", color = HerbalCardTextMuted)
            } else {
                LazyColumn(Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(history) { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, HerbalGoldAccent.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val entryBitmap = entry.bitmap
                            if (entryBitmap != null) {
                                Image(entryBitmap.asImageBitmap(), entry.name, Modifier.size(58.dp).clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
                            } else {
                                Image(painterResource(entry.imageResId ?: R.drawable.img_hero_herbs), entry.name, Modifier.size(58.dp).clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
                            }
                            Column {
                                Text(entry.timestamp, color = HerbalCardTextDark, fontWeight = FontWeight.Bold)
                                Text("${entry.confidence}% confidence, +${entry.gramsAdded} g", color = HerbalCardTextMuted, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = HerbalDarkGreen)) {
                Text("Done", color = HerbalGoldLight)
            }
        },
        containerColor = HerbalBeigeContainer
    )
}

@Composable
private fun AddHerbDialog(onDismiss: () -> Unit, onAdd: (String, Int) -> Unit) {
    var name by remember { mutableStateOf("") }
    var grams by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add herb", color = HerbalCardTextDark, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Name") }, modifier = Modifier.testTag("dialog_herb_name_input"))
                OutlinedTextField(
                    grams,
                    { grams = it.filter(Char::isDigit) },
                    label = { Text("Grams") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.testTag("dialog_herb_grams_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(name, grams.toIntOrNull() ?: 0) },
                colors = ButtonDefaults.buttonColors(containerColor = HerbalDarkGreen),
                modifier = Modifier.testTag("dialog_confirm_button")
            ) {
                Text("Add", color = HerbalGoldLight)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("dialog_dismiss_button")) {
                Text("Cancel", color = HerbalGoldAccent)
            }
        },
        containerColor = HerbalBeigeContainer
    )
}
