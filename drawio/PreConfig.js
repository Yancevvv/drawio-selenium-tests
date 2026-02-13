// PreConfig.js для Draw.io с поддержкой плагинов
window.ALLOW_CUSTOM_PLUGINS = true;
window.DRAWIO_CONFIG = window.DRAWIO_CONFIG || {};
window.DRAWIO_CONFIG.autoSave = false;
window.DRAWIO_CONFIG.language = 'en';

// Инициализация плагинов
window.DRAWIO_PLUGINS = window.DRAWIO_PLUGINS || [];
if (!window.DRAWIO_PLUGINS.includes('comprehension')) {
    window.DRAWIO_PLUGINS.push('comprehension');
}

// Функция загрузки плагинов для разных версий draw.io
function initDrawIOPlugins() {
    console.log('Initializing Draw.io plugins...');

    function loadPlugins() {
        if (window.DRAWIO_PLUGINS && Array.isArray(window.DRAWIO_PLUGINS)) {
            window.DRAWIO_PLUGINS.forEach(function(pluginName) {
                var script = document.createElement('script');
                script.src = 'plugins/' + pluginName + '.js';
                script.async = false;
                script.onload = function() {
                    console.log('Plugin loaded:', pluginName);
                    // Создаем глобальную переменную для проверки загрузки плагина
                    window[pluginName + 'Loaded'] = true;
                };
                document.head.appendChild(script);
            });
        }
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', loadPlugins);
    } else {
        loadPlugins();
    }
}

initDrawIOPlugins();