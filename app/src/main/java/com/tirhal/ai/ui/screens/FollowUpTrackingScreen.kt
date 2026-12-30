package com.tirhal.ai.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.ContentCopy
import com.tirhal.ai.ui.components.ScaledButton as Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.tirhal.ai.ui.components.ScaledOutlinedButton as OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tirhal.ai.data.local.DatabaseProvider
import com.tirhal.ai.data.local.entity.ClientEntity
import com.tirhal.ai.data.local.entity.TravelerEntity
import com.tirhal.ai.data.local.relations.clientForFollowUp

@Composable
fun FollowUpTrackingScreen() {
    val context = LocalContext.current
    val database = remember { DatabaseProvider.getDatabase(context) }

    val clientsList by database.clientDao().getAllClients().collectAsState(initial = emptyList())
    val travelersList by database.travelerDao().getAllTravelers().collectAsState(initial = emptyList())
    val bookingsList by database.bookingDao().getAllBookings().collectAsState(initial = emptyList())
    val followUpsList by database.followUpActionDao().getAllFollowUpActions().collectAsState(initial = emptyList())

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("ماذا أفعل اليوم؟", "متابعة المبالغ المتبقية", "متابعة ما بعد السفر", "المتوقع عودتهم للسفر")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        ScrollableTabRow(
            selectedTabIndex = selectedTabIndex,
            edgePadding = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedTabIndex) {
            0 -> TodayActionsSection(clientsList, travelersList, followUpsList, context)
            1 -> PendingPaymentsSection(clientsList, bookingsList, context)
            2 -> PostTripFollowUpSection(clientsList, bookingsList, context)
            3 -> ExpectedReturnSection(clientsList, bookingsList, context)
        }
    }
}

@Composable
fun TodayActionsSection(
    clients: List<ClientEntity>,
    travelers: List<TravelerEntity>,
    followUps: List<com.tirhal.ai.data.local.entity.FollowUpActionEntity>,
    context: Context
) {
    if (followUps.isEmpty()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AssignmentTurnedIn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(12.dp))
                Text("لا توجد مهام معلقة لهذا اليوم. جميع المتابعات مكتملة!")
            }
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(followUps) { action ->
                val traveler = travelers.find { it.id == action.travelerId }
                val client = clientForFollowUp(action, travelers, clients)
                val clientName = client?.fullName ?: traveler?.fullName ?: "عميل"
                val travelerLabel = traveler?.fullName?.let { " | المسافر: $it" } ?: ""
                val phone = client?.whatsappNumber ?: client?.phoneNumber ?: traveler?.phoneNumber ?: ""

                val message = "مرحبًا أستاذ ${clientName}، نود تذكيرك بخصوص: ${action.description} - مكتب ترحال AI للخدمات والسفريات."

                FollowUpCardItem(
                    title = "مهمة: ${action.actionType}",
                    subtitle = "العميل: $clientName$travelerLabel | التاريخ: ${action.dueDate}",
                    description = action.description,
                    message = message,
                    phoneNumber = phone,
                    context = context
                )
            }
        }
    }
}

@Composable
fun PendingPaymentsSection(
    clients: List<ClientEntity>,
    bookings: List<com.tirhal.ai.data.local.entity.BookingEntity>,
    context: Context
) {
    val pendingBookings = bookings.filter { it.totalAmount > it.paidAmount }

    if (pendingBookings.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("جميع المبالغ المحصلة مكتملة ولا يوجد مستحقات متبقية.")
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(pendingBookings) { booking ->
                val client = clients.find { it.id == booking.clientId }
                val clientName = client?.fullName ?: "عميل"
                val phone = client?.whatsappNumber ?: client?.phoneNumber ?: ""
                val remaining = booking.totalAmount - booking.paidAmount

                val message = "أهلاً أستاذ ${clientName} العزيز، نود تذكيرك بوجود مبلغ متبقٍ قدره ($remaining ريال) على الحجز رقم (${booking.bookingReference}). يسعدنا استكمال السداد عبر وسائل السداد المتاحة في ترحال AI."

                FollowUpCardItem(
                    title = "متابعة مبلغ متبقٍ (حجز: ${booking.bookingReference})",
                    subtitle = "العميل: $clientName | المتبقي: $remaining ريال",
                    description = "إجمالي الحجز: ${booking.totalAmount} ريال | المدفوع: ${booking.paidAmount} ريال",
                    message = message,
                    phoneNumber = phone,
                    context = context
                )
            }
        }
    }
}

@Composable
fun PostTripFollowUpSection(
    clients: List<ClientEntity>,
    bookings: List<com.tirhal.ai.data.local.entity.BookingEntity>,
    context: Context
) {
    val completedBookings = bookings.filter { it.status == "مكتمل" }

    if (completedBookings.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("لا توجد رحلات مكتملة مؤخراً لمتابعة ما بعد السفر.")
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(completedBookings) { booking ->
                val client = clients.find { it.id == booking.clientId }
                val clientName = client?.fullName ?: "عميل"
                val phone = client?.whatsappNumber ?: client?.phoneNumber ?: ""

                val message = "حمدًا لله على سلامتكم أستاذ ${clientName}! نتمنى أن تكون رحلتكم برقم (${booking.bookingReference}) كانت مريحة وممتعة. يهُمنا رأيكم وتقييمكم لخدمات ترحال AI."

                FollowUpCardItem(
                    title = "متابعة ما بعد السفر وتقييم التجربة",
                    subtitle = "العميل: $clientName | تاريخ الحجز: ${booking.bookingDate}",
                    description = "الاطمئنان على وصول العميل وسؤال عن انطباعه عن الخدمات والمقاعد.",
                    message = message,
                    phoneNumber = phone,
                    context = context
                )
            }
        }
    }
}

@Composable
fun ExpectedReturnSection(
    clients: List<ClientEntity>,
    bookings: List<com.tirhal.ai.data.local.entity.BookingEntity>,
    context: Context
) {
    val inactiveClients = clients.filter { client ->
        val clientBookings = bookings.filter { it.clientId == client.id }
        clientBookings.all { it.status == "مكتمل" } || clientBookings.isEmpty()
    }

    if (inactiveClients.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("لا يوجد عملاء منقطعين في الوقت الحالي.")
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(inactiveClients) { client ->
                val phone = client.whatsappNumber ?: client.phoneNumber
                val message = "أهلاً أستاذ ${client.fullName}، اشتقنا لرحلاتك مع ترحال AI! بناءً على جدول سفرك المعتاد كل (${client.travelCycleMonths} أشهر)، لدينا عروض طيران وحافلات جديدة ومميزة لمواسم السفر القادمة. هل تخطط لرحلة قريبة؟"

                FollowUpCardItem(
                    title = "عميل متوقع عودته للسفر (دورة السفر: ${client.travelCycleMonths} أشهر)",
                    subtitle = "العميل: ${client.fullName} | هاتف: ${client.phoneNumber}",
                    description = "الوجهات المفضلة للعميل: ${client.preferredDestinations ?: "غير محددة"}",
                    message = message,
                    phoneNumber = phone,
                    context = context
                )
            }
        }
    }
}

@Composable
fun FollowUpCardItem(
    title: String,
    subtitle: String,
    description: String,
    message: String,
    phoneNumber: String,
    context: Context
) {
    var editableMessage by remember(message) { mutableStateOf(message) }
    var draftMessage by remember { mutableStateOf(message) }
    var showMessageEditor by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = description, style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(10.dp)
            ) {
                Text(
                    text = "💬 الرسالة الجاهزة (قابلة للتعديل):\n\"$editableMessage\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = { draftMessage = editableMessage; showMessageEditor = true },
                modifier = Modifier.fillMaxWidth()
            ) { Text("تعديل الرسالة قبل الإرسال") }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("رسالة ترحال", editableMessage)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "تم نسخ الرسالة إلى الحافظة", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.height(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("نسخ الرسالة")
                }

                Button(
                    onClick = {
                        val cleanPhone = phoneNumber.replace(Regex("[^0-9]"), "")
                        val uri = if (cleanPhone.isNotBlank()) {
                            Uri.parse("https://api.whatsapp.com/send?phone=$cleanPhone&text=${Uri.encode(editableMessage)}")
                        } else {
                            Uri.parse("https://api.whatsapp.com/send?text=${Uri.encode(editableMessage)}")
                        }
                        val intent = Intent(Intent.ACTION_VIEW, uri)
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "تعذر فتح WhatsApp، تأكد من تثبيت التطبيق", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.height(16.dp), tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp", color = Color.White)
                }

                OutlinedButton(
                    onClick = {
                        val smsPhone = phoneNumber.replace(Regex("[^0-9+]"), "")
                        if (smsPhone.isBlank()) {
                            Toast.makeText(context, "لا يوجد رقم هاتف صالح لإرسال SMS", Toast.LENGTH_SHORT).show()
                        } else {
                            val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("smsto:$smsPhone")
                                putExtra("sms_body", editableMessage)
                            }
                            try {
                                context.startActivity(smsIntent)
                            } catch (_: Exception) {
                                Toast.makeText(context, "لا يوجد تطبيق رسائل SMS متاح على الجهاز", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("SMS") }
            }
        }
    }

    if (showMessageEditor) {
        AlertDialog(
            onDismissRequest = { showMessageEditor = false },
            title = { Text("تعديل رسالة المتابعة") },
            text = {
                OutlinedTextField(
                    value = draftMessage,
                    onValueChange = { draftMessage = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    maxLines = 8,
                    label = { Text("نص الرسالة") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    editableMessage = draftMessage
                    showMessageEditor = false
                }) { Text("حفظ التعديل") }
            },
            dismissButton = {
                TextButton(onClick = { showMessageEditor = false }) { Text("إلغاء") }
            }
        )
    }
}
