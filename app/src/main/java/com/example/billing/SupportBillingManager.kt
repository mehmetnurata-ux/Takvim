package com.example.billing

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.consumePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object SupportBillingCatalog {
    data class TierDefinition(
        val productId: String,
        val title: String,
        val description: String,
        val badgeLabel: String
    )

    val tiers: List<TierDefinition> = listOf(
        TierDefinition(
            productId = "support_tier_1",
            title = "Çay / Kahve İkramı",
            description = "Küçük bir tebessüm ve gönülden katkı",
            badgeLabel = "Küçük Destek"
        ),
        TierDefinition(
            productId = "support_tier_2",
            title = "Gönülden Destek",
            description = "Geliştirme ve bakım masraflarına katkı",
            badgeLabel = "Orta Destek"
        ),
        TierDefinition(
            productId = "support_tier_3",
            title = "Büyük Destek",
            description = "Yeni özellikler ve sürdürülebilirlik için güçlü destek",
            badgeLabel = "Büyük Destek"
        )
    )
}

data class SupportTierUiModel(
    val productId: String,
    val title: String,
    val description: String,
    val badgeLabel: String,
    val formattedPrice: String? = null,
    val isAvailableInPlay: Boolean = false
)

data class SupportBillingUiState(
    val isLoading: Boolean = true,
    val isBillingReady: Boolean = false,
    val isPurchaseBusy: Boolean = false,
    val tiers: List<SupportTierUiModel> = SupportBillingCatalog.tiers.map {
        SupportTierUiModel(
            productId = it.productId,
            title = it.title,
            description = it.description,
            badgeLabel = it.badgeLabel
        )
    },
    val thankYouMessage: String? = null,
    val pendingMessage: String? = null,
    val errorMessage: String? = null
) {
    val hasAnyPlayProduct: Boolean
        get() = tiers.any { it.isAvailableInPlay }
}

class SupportBillingManager(
    context: Context,
    private val scope: CoroutineScope
) {
    private val appContext = context.applicationContext

    private val _uiState = MutableStateFlow(SupportBillingUiState())
    val uiState: StateFlow<SupportBillingUiState> = _uiState.asStateFlow()

    private val productDetailsMap = mutableMapOf<String, ProductDetails>()
    private val offerTokensMap = mutableMapOf<String, String?>()

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                val list = purchases.orEmpty()
                if (list.isNotEmpty()) {
                    scope.launch { handlePurchases(list, showThankYou = true) }
                } else {
                    _uiState.update { it.copy(isPurchaseBusy = false) }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _uiState.update { it.copy(isPurchaseBusy = false, errorMessage = null) }
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                scope.launch { queryAndConsumeExistingPurchases(showThankYou = false) }
            }
            else -> {
                _uiState.update {
                    it.copy(
                        isPurchaseBusy = false,
                        errorMessage = "İşlem tamamlanamadı. Lütfen daha sonra tekrar deneyin."
                    )
                }
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .enableAutoServiceReconnection()
        .build()

    fun start() {
        if (billingClient.isReady) {
            refresh()
            return
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        runCatching {
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        _uiState.update { it.copy(isBillingReady = true) }
                        scope.launch { refreshProductsAndExistingPurchases() }
                    } else {
                        _uiState.update { it.copy(isLoading = false, isBillingReady = false) }
                    }
                }

                override fun onBillingServiceDisconnected() {
                    // enableAutoServiceReconnection() otomatik yeniden bağlanır.
                }
            })
        }.onFailure {
            _uiState.update { it.copy(isLoading = false, isBillingReady = false) }
        }
    }

    fun refresh() {
        if (!billingClient.isReady) {
            start()
            return
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        scope.launch { refreshProductsAndExistingPurchases() }
    }

    fun onResumeCheck() {
        if (billingClient.isReady) {
            scope.launch { queryAndConsumeExistingPurchases(showThankYou = true) }
        }
    }

    fun launchSupportPurchase(activity: Activity, productId: String) {
        val details = productDetailsMap[productId]
        if (details == null || !billingClient.isReady) {
            _uiState.update {
                it.copy(errorMessage = "Bu paket şu an Google Play üzerinden kullanılamıyor.")
            }
            return
        }

        _uiState.update {
            it.copy(isPurchaseBusy = true, errorMessage = null, pendingMessage = null)
        }

        val offerToken = offerTokensMap[productId]
        val productDetailsParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (!offerToken.isNullOrBlank()) {
            productDetailsParamsBuilder.setOfferToken(offerToken)
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParamsBuilder.build()))
            .build()

        val launchResult = billingClient.launchBillingFlow(activity, flowParams)
        if (launchResult.responseCode != BillingClient.BillingResponseCode.OK) {
            _uiState.update {
                it.copy(
                    isPurchaseBusy = false,
                    errorMessage = if (launchResult.responseCode == BillingClient.BillingResponseCode.USER_CANCELED) {
                        null
                    } else {
                        "Ödeme penceresi açılamadı. Lütfen tekrar deneyin."
                    }
                )
            }
        }
    }

    fun clearStatusMessages() {
        _uiState.update {
            it.copy(thankYouMessage = null, pendingMessage = null, errorMessage = null)
        }
    }

    fun release() {
        runCatching { billingClient.endConnection() }
    }

    private suspend fun refreshProductsAndExistingPurchases() {
        val productList = SupportBillingCatalog.tiers.map { tier ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(tier.productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        val result = withContext(Dispatchers.IO) {
            billingClient.queryProductDetails(params)
        }

        productDetailsMap.clear()
        offerTokensMap.clear()

        if (result.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            val fetchedById = result.productDetailsList.orEmpty().associateBy { it.productId }
            val updatedTiers = SupportBillingCatalog.tiers.map { definition ->
                val details = fetchedById[definition.productId]
                val offer = details?.oneTimePurchaseOfferDetailsList?.firstOrNull()
                if (details != null && offer != null) {
                    productDetailsMap[definition.productId] = details
                    offerTokensMap[definition.productId] = offer.offerToken
                    SupportTierUiModel(
                        productId = definition.productId,
                        title = definition.title,
                        description = definition.description,
                        badgeLabel = definition.badgeLabel,
                        formattedPrice = offer.formattedPrice,
                        isAvailableInPlay = true
                    )
                } else {
                    SupportTierUiModel(
                        productId = definition.productId,
                        title = definition.title,
                        description = definition.description,
                        badgeLabel = definition.badgeLabel
                    )
                }
            }
            _uiState.update {
                it.copy(isLoading = false, isBillingReady = true, tiers = updatedTiers)
            }
        } else {
            _uiState.update { it.copy(isLoading = false) }
        }

        queryAndConsumeExistingPurchases(showThankYou = false)
    }

    private suspend fun queryAndConsumeExistingPurchases(showThankYou: Boolean) {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        val purchasesResult = withContext(Dispatchers.IO) {
            billingClient.queryPurchasesAsync(params)
        }

        if (purchasesResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            handlePurchases(purchasesResult.purchasesList, showThankYou = showThankYou)
        } else {
            _uiState.update { it.copy(isPurchaseBusy = false) }
        }
    }

    private suspend fun handlePurchases(purchases: List<Purchase>, showThankYou: Boolean) {
        var consumedAny = false
        var hasPending = false

        for (purchase in purchases) {
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    val consumeParams = ConsumeParams.newBuilder()
                        .setPurchaseToken(purchase.purchaseToken)
                        .build()
                    val consumeResult = withContext(Dispatchers.IO) {
                        billingClient.consumePurchase(consumeParams)
                    }
                    if (consumeResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        consumedAny = true
                    }
                }
                Purchase.PurchaseState.PENDING -> hasPending = true
            }
        }

        _uiState.update { state ->
            state.copy(
                isPurchaseBusy = false,
                thankYouMessage = if (consumedAny && showThankYou) {
                    "Gönüllü desteğiniz ve güzel niyetiniz için çok teşekkür ederiz. Allah razı olsun."
                } else {
                    state.thankYouMessage
                },
                pendingMessage = if (hasPending) {
                    "Ödemeniz onay bekliyor. Tamamlandığında otomatik olarak işlenecektir."
                } else if (consumedAny) {
                    null
                } else {
                    state.pendingMessage
                }
            )
        }
    }
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
