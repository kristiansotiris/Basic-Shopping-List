package com.example.shoppinglist

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class ShoppingListItem(val id: Int, var name: String, var quantity: Int, var isEditing: MutableState<Boolean> = mutableStateOf(false))
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowShoppingItems(
    shoppingListItem: SnapshotStateList<ShoppingListItem>,
    onEditClick: (ShoppingListItem) -> Unit,
    onDelete: (ShoppingListItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(shoppingListItem, key = { it.id }) { item ->
            var editedItemName by remember { mutableStateOf(item.name) }
            var editedItemQuantity by remember { mutableIntStateOf(item.quantity) }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (item.isEditing.value) {
                        OutlinedTextField(
                            value = editedItemName,
                            onValueChange = { editedItemName = it },
                            singleLine = true,
                            label = { Text("Item Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = editedItemQuantity.toString(),
                            onValueChange = { editedItemQuantity = it.toIntOrNull() ?: 1 },
                            singleLine = true,
                            label = { Text("Quantity") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = {
                                    item.name = editedItemName
                                    item.quantity = editedItemQuantity
                                    item.isEditing.value = false
                                }
                            ) {
                                Text("Save")
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = item.name, style = MaterialTheme.typography.titleMedium)
                                Text(text = "Quantity: ${item.quantity}", style = MaterialTheme.typography.bodyMedium)
                            }
                            Row {
                                Button(
                                    onClick = { onEditClick(item) },
                                    modifier = Modifier.padding(end = 8.dp)
                                ) {
                                    Text("Edit")
                                }
                                Button(onClick = { onDelete(item) }) {
                                    Text("Delete")
                                }

                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListApp() {
    val shoppingList = remember { mutableStateListOf<ShoppingListItem>() }
    var showDialog by remember { mutableStateOf(false) }
    var newItemName by remember { mutableStateOf("") }
    var newItemQuantity by remember { mutableIntStateOf(1) }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Top) {
        Button(
            onClick = { showDialog = true },
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(16.dp)
        ) {
            Text("Add Item")
        }

        ShowShoppingItems(shoppingList, onEditClick = { item -> item.isEditing.value = true }, onDelete = { item -> shoppingList.remove(item)})
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(onClick = {
                        if (newItemName.isNotBlank()) {
                            val newItem = ShoppingListItem(
                                id = shoppingList.size + 1,
                                name = newItemName,
                                quantity = newItemQuantity
                            )
                            shoppingList.add(newItem)
                            showDialog = false
                            newItemName = ""
                            newItemQuantity = 1
                        }
                    }) {
                        Text("Add $newItemName")
                    }
                    Button(onClick = { showDialog = false }) {
                        Text("Cancel")
                    }
                }
            },
            title = { Text("Add Item") },
            text = {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = newItemName,
                        onValueChange = { newItemName = it },
                        singleLine = true,
                        label = { Text("Item Name") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    )
                    OutlinedTextField(
                        value = newItemQuantity.toString(),
                        onValueChange = { newItemQuantity = it.toIntOrNull() ?: 1 },
                        singleLine = true,
                        label = { Text("Quantity") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    )
                }
            }
        )
    }
}
