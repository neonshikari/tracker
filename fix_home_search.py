import re

with open("app/src/main/java/com/example/ui/screens/HomeScreen.kt", "r") as f:
    content = f.read()

# 1. Remove the Visual Search button and Search Local button from TopBar
pattern_buttons = """                        IconButton(
                            onClick = { showVisualSearchDialog = true },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(DarkSurface)
                                .border(1.dp, PurplePrimary.copy(alpha = 0.6f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CenterFocusWeak,
                                contentDescription = "Visual Search Camera",
                                tint = PurplePrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = { showSearchBar = !showSearchBar },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(DarkSurface)
                                .border(1.dp, DarkCardBorder, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "Search Local",
                                tint = OnDarkTextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }"""

content = content.replace(pattern_buttons, "")

# 2. Remove AnimatedVisibility from TopBar
pattern_animated = """                // Expandable Search Bar
                AnimatedVisibility(visible = showSearchBar) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        placeholder = { Text("Search your tracked media...", fontSize = 13.sp, color = OnDarkTextMuted) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PurplePrimary,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface
                        )
                    )
                }"""

content = content.replace(pattern_animated, "")

# 3. Add to the categories section
pattern_categories = """                    com.example.ui.components.SortControlRow(
                        selectedSortOption = selectedSortOption,
                        sortDirection = sortDirection,
                        onSortOptionSelected = { viewModel.selectSortOption(it) },
                        onToggleDirection = { viewModel.toggleSortDirection() }
                    )
                }"""

replacement_categories = """                    com.example.ui.components.SortControlRow(
                        selectedSortOption = selectedSortOption,
                        sortDirection = sortDirection,
                        onSortOptionSelected = { viewModel.selectSortOption(it) },
                        onToggleDirection = { viewModel.toggleSortDirection() }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showSearchBar = !showSearchBar }
                            .border(1.dp, DarkCardBorder, RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = OnDarkTextSecondary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Search Tracked Media", color = OnDarkTextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }

                    AnimatedVisibility(visible = showSearchBar) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.updateSearchQuery(it) },
                            placeholder = { Text("Search your tracked media...", fontSize = 13.sp, color = OnDarkTextMuted) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PurplePrimary,
                                unfocusedBorderColor = DarkCardBorder,
                                focusedContainerColor = DarkSurface,
                                unfocusedContainerColor = DarkSurface
                            )
                        )
                    }
                }"""

content = content.replace(pattern_categories, replacement_categories)

with open("app/src/main/java/com/example/ui/screens/HomeScreen.kt", "w") as f:
    f.write(content)
