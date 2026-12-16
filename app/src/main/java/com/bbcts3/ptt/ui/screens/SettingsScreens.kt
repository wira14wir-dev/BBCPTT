@Composable
fun ServerListScreen(vm: Bbcts3ViewModel) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingServer by remember { mutableStateOf<Ts3ServerConfig?>(null) }

    NavyScreenContainer {
        NavyTopBar(title = "Daftar Server TS3") { vm.settingsSubPage = null }
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            NavyActionPill(text = "+ Tambah Server TS3") { showAddDialog = true }
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(vm.savedServers, key = { it.id }) { srv ->
                    val isSelected = vm.selectedServer?.id == srv.id
                    val isDefault = vm.defaultServerId == srv.id
                    NavyCard(
                        modifier = Modifier.clickable {
                            vm.selectServer(srv)
                            vm.settingsSubPage = null
                        }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(srv.name, color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                Text("${srv.host}:${srv.port} • Nick: ${srv.nickname}", color = TextSecondary, fontSize = 13.sp)
                                if (srv.channelName.isNotBlank()) {
                                    Text("Channel: ${srv.channelName}", color = TextSecondary, fontSize = 12.sp)
                                }
                                if (isSelected) {
                                    Text("Server Dipilih", color = SuccessGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            IconButton(onClick = { vm.toggleDefaultServer(srv.id) }) {
                                Icon(
                                    imageVector = Icons.Default.PushPin,
                                    contentDescription = "Pin Default",
                                    tint = if (isDefault) AmberWarning else TextSecondary
                                )
                            }
                            IconButton(onClick = { editingServer = srv }) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Server",
                                    tint = CyanAccent
                                )
                            }
                            IconButton(onClick = { vm.deleteServer(srv.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Hapus Server",
                                    tint = DangerRed
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        ServerFormDialog(
            title = "Tambah Server TeamSpeak 3",
            initial = null,
            onDismiss = { showAddDialog = false },
            onSave = { name, host, port, nick, channel, pass ->
                vm.addServer(name, host, port, nick, channel, pass)
                showAddDialog = false
            }
        )
    }

    editingServer?.let { target ->
        ServerFormDialog(
            title = "Edit Server TeamSpeak 3",
            initial = target,
            onDismiss = { editingServer = null },
            onSave = { name, host, port, nick, channel, pass ->
                vm.updateServer(target.id, name, host, port, nick, channel, pass)
                editingServer = null
            }
        )
    }
}

@Composable
private fun ServerFormDialog(
    title: String,
    initial: Ts3ServerConfig?,
    onDismiss: () -> Unit,
    onSave: (String, String, Int, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var host by remember { mutableStateOf(initial?.host ?: "") }
    var port by remember { mutableStateOf((initial?.port ?: 9987).toString()) }
    var nick by remember { mutableStateOf(initial?.nickname ?: "BBCTS3_User") }
    var channel by remember { mutableStateOf(initial?.channelName ?: "") }
    var password by remember { mutableStateOf(initial?.password ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyCardSurface,
        title = { Text(title, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Label Server") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = host,
                    onValueChange = { host = it },
                    label = { Text("Alamat IP / Domain TS3") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = port,
                    onValueChange = { port = it },
                    label = { Text("Port (Default 9987)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = nick,
                    onValueChange = { nick = it },
                    label = { Text("Nickname Anda") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = channel,
                    onValueChange = { channel = it },
                    label = { Text("Channel Tujuan (Opsional)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password Server (Opsional)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (host.isNotBlank()) {
                    onSave(name, host, port.toIntOrNull() ?: 9987, nick, channel, password)
                }
            }) {
                Text("Simpan", color = CyanAccent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = TextSecondary)
            }
        }
    )
}
