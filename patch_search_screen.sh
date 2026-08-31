sed -i '/showAllOption = false/!b;n;a\
\
                if (searchCategory == com.example.data.MediaType.MUSIC) {\
                    Spacer(modifier = Modifier.height(8.dp))\
                    Row(\
                        modifier = Modifier.fillMaxWidth(),\
                        horizontalArrangement = Arrangement.spacedBy(8.dp)\
                    ) {\
                        com.example.data.MusicSearchOption.entries.forEach { option ->\
                            val isSelected = option == musicSearchOption\
                            FilterChip(\
                                selected = isSelected,\
                                onClick = { viewModel.selectInternetSearchMusicOption(option) },\
                                label = { Text(option.displayName, fontSize = 12.sp) },\
                                colors = FilterChipDefaults.filterChipColors(\
                                    selectedContainerColor = PurplePrimary,\
                                    selectedLabelColor = Color.Black,\
                                    containerColor = DarkSurface,\
                                    labelColor = OnDarkTextSecondary\
                                ),\
                                border = FilterChipDefaults.filterChipBorder(\
                                    borderColor = if (isSelected) PurplePrimary else DarkCardBorder,\
                                    enabled = true,\
                                    selected = isSelected\
                                )\
                            )\
                        }\
                    }\
                }' app/src/main/java/com/example/ui/screens/SearchScreen.kt
